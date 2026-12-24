package com.example.game

import com.example.data.BusModel
import com.example.data.BusUpgradeLevels
import com.example.data.RouteEnvironment
import com.example.data.RouteMode
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin
import kotlin.random.Random

enum class TrafficKind {
    CARGO_TRUCK,
    MOUNTAIN_SUV,
    HILL_TAXI
}

data class TrafficEntity(
    val id: Int,
    var laneX: Float,       // -0.64, 0.0, +0.64
    var targetLaneX: Float,
    var z: Float,           // 0f = player, 100f = horizon
    var speedKmh: Float,
    val kind: TrafficKind,
    val bodyColorHex: Long,
    var nearMissAwarded: Boolean = false
)

data class CoinEntity(
    val id: Int,
    val laneX: Float,
    var z: Float,
    var collected: Boolean = false
)

data class SnowFlake(
    var x: Float, // 0..1 normalized
    var y: Float, // 0..1 normalized
    val speed: Float,
    val size: Float
)

data class FloatingCallout(
    val text: String,
    var ageSec: Float = 0f,
    val isPositive: Boolean = true
)

data class DriveInput(
    val steerLeft: Boolean = false,
    val steerRight: Boolean = false,
    val steerSlider: Float? = null, // -1..1 when in SLIDER mode
    val accelerating: Boolean = false,
    val braking: Boolean = false
)

data class SimulationEvent(
    val coinPicked: Boolean = false,
    val nearMiss: Boolean = false,
    val crashed: Boolean = false,
    val finished: Boolean = false
)

class HighwayWorld(
    val bus: BusModel,
    val upgrades: BusUpgradeLevels,
    val route: RouteMode
) {
    private val rng = Random(System.currentTimeMillis())
    private var nextId = 1

    var playerX: Float = 0f
    var steerVisual: Float = 0f // -1..1 body lean
    var speedKmh: Float = 38f
    var roadScroll: Float = 0f
    var distanceKm: Float = 0f
    var currentCurve: Float = 0f
    var targetCurve: Float = 0f
    var curvePhase: Float = 0f
    var tunnelIntensity: Float = 0f // 0..1 for Banihal tunnel overhead sections

    var armor: Int = bus.maxArmor
    var invulnerableSec: Float = 0f
    var shakeSec: Float = 0f
    var hornWaveSec: Float = 0f
    var headlightsOn: Boolean = route.environment == RouteEnvironment.BANIHAL_TUNNEL

    var coinsCollected: Int = 0
    var nearMisses: Int = 0
    var paused: Boolean = false
    var ended: Boolean = false
    var victory: Boolean = false

    val traffic = mutableListOf<TrafficEntity>()
    val coins = mutableListOf<CoinEntity>()
    val snowflakes = List(48) {
        SnowFlake(
            x = rng.nextFloat(),
            y = rng.nextFloat(),
            speed = 0.22f + rng.nextFloat() * 0.45f,
            size = 2f + rng.nextFloat() * 3.5f
        )
    }
    var callout: FloatingCallout? = null

    private var trafficSpawnTimer = 0.9f
    private var coinSpawnTimer = 0.55f

    val maxSpeedKmh: Float
        get() = bus.baseTopSpeedKmh + upgrades.engineBonusKmh()

    val gear: Int
        get() = when {
            speedKmh < 8f -> 0
            speedKmh < 28f -> 1
            speedKmh < 52f -> 2
            speedKmh < 78f -> 3
            speedKmh < 104f -> 4
            speedKmh < 132f -> 5
            else -> 6
        }

    init {
        // Seed a couple of distant vehicles & coins immediately so frame 1 looks alive
        traffic.add(
            TrafficEntity(
                id = nextId++,
                laneX = -0.62f,
                targetLaneX = -0.62f,
                z = 52f,
                speedKmh = 54f,
                kind = TrafficKind.CARGO_TRUCK,
                bodyColorHex = 0xFFE65100
            )
        )
        traffic.add(
            TrafficEntity(
                id = nextId++,
                laneX = 0.62f,
                targetLaneX = 0.62f,
                z = 78f,
                speedKmh = 68f,
                kind = TrafficKind.MOUNTAIN_SUV,
                bodyColorHex = 0xFFECEFF1
            )
        )
        for (i in 0..3) {
            coins.add(CoinEntity(id = nextId++, laneX = 0f, z = 28f + i * 11f))
        }
    }

    fun triggerHorn(): Boolean {
        if (hornWaveSec > 0.15f) return false
        hornWaveSec = 0.75f
        // Friendly arcade touch: nearby vehicles in your lane gently nudge aside!
        var nudged = false
        for (veh in traffic) {
            if (veh.z in 12f..56f && abs(veh.laneX - playerX) < 0.42f) {
                veh.targetLaneX = if (playerX >= 0f) -0.62f else 0.62f
                nudged = true
            }
        }
        if (nudged) {
            callout = FloatingCallout("LANE CLEARED!", isPositive = true)
        }
        return true
    }

    fun toggleHeadlights() {
        headlightsOn = !headlightsOn
    }

    fun step(dtRaw: Float, input: DriveInput): SimulationEvent {
        if (paused || ended) return SimulationEvent()
        val dt = dtRaw.coerceIn(0.001f, 0.05f)
        var event = SimulationEvent()

        // Smooth acceleration & braking
        val accelRate = 34f + upgrades.engine * 6f
        val brakeRate = 68f + (bus.baseBraking + upgrades.brakingBonus()) * 42f
        val coastDrag = if (abs(playerX) > 1.02f) 30f else 9f

        speedKmh = when {
            input.braking -> (speedKmh - brakeRate * dt).coerceAtLeast(0f)
            input.accelerating -> (speedKmh + accelRate * dt).coerceAtMost(maxSpeedKmh)
            else -> {
                val cruiseTarget = if (abs(playerX) > 1.02f) 24f else 46f
                if (speedKmh > cruiseTarget) (speedKmh - coastDrag * dt).coerceAtLeast(cruiseTarget)
                else (speedKmh + 14f * dt).coerceAtMost(cruiseTarget)
            }
        }

        // Gentle off-road speed cap on gravel shoulders
        if (abs(playerX) > 1.05f && speedKmh > maxSpeedKmh * 0.68f) {
            speedKmh -= 34f * dt
        }

        // Dynamic mountain road curvature
        curvePhase += dt * (0.28f + (speedKmh / 240f))
        targetCurve = (sin(curvePhase) * 0.72f + sin(curvePhase * 0.43f + 1.2f) * 0.55f) *
            route.curveIntensity
        currentCurve += (targetCurve - currentCurve) * (dt * 1.6f)

        // Banihal tunnel ambient pulse
        tunnelIntensity = if (route.environment == RouteEnvironment.BANIHAL_TUNNEL) {
            val wave = sin(distanceKm * PI.toFloat() * 1.4f)
            ((wave + 0.25f) * 1.3f).coerceIn(0f, 1f)
        } else 0f

        // Steering response + curve centrifugal drift pull
        val handlingGrip = if (route.environment == RouteEnvironment.ZOJILA_SNOW) 0.78f else 1.0f
        val steerRate = (1.55f + (bus.baseHandling + upgrades.handlingBonus()) * 1.15f) * handlingGrip
        val steerCmd = input.steerSlider?.coerceIn(-1f, 1f) ?: when {
            input.steerLeft && !input.steerRight -> -1f
            input.steerRight && !input.steerLeft -> 1f
            else -> 0f
        }
        val speedFactor = (speedKmh / 70f).coerceIn(0.25f, 1.15f)
        val centrifugal = -currentCurve * (speedKmh / 145f) * 0.52f
        playerX = (playerX + (steerCmd * steerRate + centrifugal) * speedFactor * dt)
            .coerceIn(-1.26f, 1.26f)
        steerVisual += (steerCmd - steerVisual) * (dt * 9f)

        // Advance highway distance & perspective scroll
        val kmDelta = (speedKmh / 3600f) * dt * 11f // snappy arcade scale (~1 km every 30-45s)
        distanceKm += kmDelta
        roadScroll += speedKmh * dt * 0.145f

        // Timers
        if (invulnerableSec > 0f) invulnerableSec = (invulnerableSec - dt).coerceAtLeast(0f)
        if (shakeSec > 0f) shakeSec = (shakeSec - dt).coerceAtLeast(0f)
        if (hornWaveSec > 0f) hornWaveSec = (hornWaveSec - dt).coerceAtLeast(0f)
        callout?.let {
            it.ageSec += dt
            if (it.ageSec > 1.25f) callout = null
        }

        // Snowfall update on Zojila Pass
        if (route.environment == RouteEnvironment.ZOJILA_SNOW) {
            for (flake in snowflakes) {
                flake.y += flake.speed * dt * (0.8f + speedKmh / 220f)
                flake.x += (steerCmd * -0.15f - currentCurve * 0.18f) * dt
                if (flake.y > 1f) {
                    flake.y = 0f
                    flake.x = rng.nextFloat()
                }
                if (flake.x < 0f) flake.x += 1f
                if (flake.x > 1f) flake.x -= 1f
            }
        }

        // Spawn traffic vehicles
        trafficSpawnTimer -= dt * (0.55f + (speedKmh / 110f)) * route.trafficDensity
        if (trafficSpawnTimer <= 0f && traffic.size < 6) {
            trafficSpawnTimer = 1.05f + rng.nextFloat() * 0.9f
            val lanes = listOf(-0.62f, 0.0f, 0.62f)
            val chosenLane = lanes[rng.nextInt(lanes.size)]
            val blockedNearHorizon = traffic.any { it.z > 76f && abs(it.laneX - chosenLane) < 0.35f }
            if (!blockedNearHorizon) {
                val roll = rng.nextFloat()
                val kind = when {
                    roll < 0.34f -> TrafficKind.CARGO_TRUCK
                    roll < 0.68f -> TrafficKind.MOUNTAIN_SUV
                    else -> TrafficKind.HILL_TAXI
                }
                val color = when (kind) {
                    TrafficKind.CARGO_TRUCK -> listOf(0xFFE65100L, 0xFF0277BDL, 0xFF558B2FL).random(rng)
                    TrafficKind.MOUNTAIN_SUV -> listOf(0xFFECEFF1L, 0xFF37474FL, 0xFF455A64L).random(rng)
                    TrafficKind.HILL_TAXI -> listOf(0xFFFBC02DL, 0xFFFDD835L).random(rng)
                }
                val baseSpeed = when (kind) {
                    TrafficKind.CARGO_TRUCK -> 42f + rng.nextFloat() * 14f
                    TrafficKind.MOUNTAIN_SUV -> 56f + rng.nextFloat() * 20f
                    TrafficKind.HILL_TAXI -> 50f + rng.nextFloat() * 18f
                }
                traffic.add(
                    TrafficEntity(
                        id = nextId++,
                        laneX = chosenLane,
                        targetLaneX = chosenLane,
                        z = 100f,
                        speedKmh = baseSpeed,
                        kind = kind,
                        bodyColorHex = color
                    )
                )
            }
        }

        // Spawn coin ribbons
        coinSpawnTimer -= dt * (0.65f + (speedKmh / 120f))
        if (coinSpawnTimer <= 0f && coins.size < 14) {
            coinSpawnTimer = 1.6f + rng.nextFloat() * 0.9f
            val lane = listOf(-0.62f, 0.0f, 0.62f).random(rng)
            val count = 3 + rng.nextInt(3)
            for (k in 0 until count) {
                coins.add(CoinEntity(id = nextId++, laneX = lane, z = 96f + k * 7f))
            }
        }

        // Update coins & pickup check
        val coinIter = coins.iterator()
        while (coinIter.hasNext()) {
            val c = coinIter.next()
            c.z -= (speedKmh * 0.48f) * dt
            if (!c.collected && c.z in 3.5f..12.5f && abs(c.laneX - playerX) < 0.34f) {
                c.collected = true
                coinsCollected += 15
                callout = FloatingCallout("+15 COIN", isPositive = true)
                event = event.copy(coinPicked = true)
            }
            if (c.collected || c.z < 1f) {
                coinIter.remove()
            }
        }

        // Update traffic & collision/near-miss checks
        val vehIter = traffic.iterator()
        while (vehIter.hasNext()) {
            val v = vehIter.next()
            v.laneX += (v.targetLaneX - v.laneX) * (dt * 3.0f)
            val relSpeed = (speedKmh - v.speedKmh).coerceAtLeast(-25f)
            v.z -= relSpeed * 0.46f * dt

            // Collision check
            if (v.z in 4.0f..11.5f && abs(v.laneX - playerX) < 0.34f) {
                if (invulnerableSec <= 0f) {
                    armor = (armor - 1).coerceAtLeast(0)
                    invulnerableSec = 1.5f
                    shakeSec = 0.45f
                    speedKmh = (speedKmh * 0.46f).coerceAtLeast(18f)
                    callout = FloatingCallout("IMPACT! -1 ARMOR", isPositive = false)
                    event = event.copy(crashed = true)
                    if (armor <= 0) {
                        ended = true
                        victory = false
                    }
                }
            } else if (!v.nearMissAwarded && v.z in 3.0f..9.5f && abs(v.laneX - playerX) in 0.34f..0.60f && speedKmh > 65f) {
                v.nearMissAwarded = true
                nearMisses += 1
                callout = FloatingCallout("NEAR MISS +25", isPositive = true)
                event = event.copy(nearMiss = true)
            }

            if (v.z < 0.8f || v.z > 112f) {
                vehIter.remove()
            }
        }

        // Victory check for non-endless routes
        if (route.targetKm > 0f && distanceKm >= route.targetKm && !ended) {
            distanceKm = route.targetKm
            ended = true
            victory = true
            event = event.copy(finished = true)
        }

        return event
    }
}
