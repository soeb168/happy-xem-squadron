package com.example.game

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

class GameEngine(
    private var heroSpec: HeroPlaneSpec = HERO_PLANES.first(),
    private val onGameFinished: (score: Int, levelReached: Int, cleared: Boolean, enemiesDestroyed: Int, xemMedals: Int, planeCode: String) -> Unit,
    private val onSoundEvent: (SoundTrigger) -> Unit,
    private val onHapticEvent: (Boolean) -> Unit
) {
    enum class SoundTrigger { SHOT, EXPLODE, EXPLODE_HEAVY, POWERUP, EMP, LEVEL_UP, HIT }

    private var nextEntityId = 1
    private var spawnTimer = 0.4f
    private var waveCounter = 0
    private var miniBossSpawned = false
    private var finalBossSpawned = false
    private var finishedEmitted = false
    private var targetPlayerX = 0.5f
    private var targetPlayerY = 0.80f
    private var useDragTarget = false

    private var state: GameSnapshot = createInitialState()

    val current: GameSnapshot
        get() = state

    private fun createInitialState(): GameSnapshot {
        val clouds = List(10) { idx ->
            CloudLayer(
                x = Random.nextFloat(),
                y = (idx / 10f) + Random.nextFloat() * 0.08f,
                width = 0.16f + Random.nextFloat() * 0.22f,
                height = 0.055f + Random.nextFloat() * 0.06f,
                speed = 0.09f + Random.nextFloat() * 0.10f,
                alpha = 0.09f + Random.nextFloat() * 0.12f
            )
        }
        val islands = List(3) { idx ->
            OceanIsland(
                x = 0.15f + idx * 0.34f + (Random.nextFloat() - 0.5f) * 0.1f,
                y = idx * 0.42f + 0.1f,
                radius = 0.07f + Random.nextFloat() * 0.05f,
                seed = Random.nextInt(1000),
                speed = 0.055f
            )
        }
        val lvl = CAMPAIGN_LEVELS.first()
        return GameSnapshot(
            phase = GamePhase.PLAYING,
            level = lvl.number,
            levelCodename = lvl.codename,
            levelTargetKills = lvl.targetKills,
            player = PlayerState(
                planeId = heroSpec.id,
                planeCode = heroSpec.code,
                lives = heroSpec.startingLives,
                maxLives = heroSpec.startingLives,
                weaponLevel = heroSpec.startingWeaponLevel,
                hasShield = heroSpec.startingShield,
                bombs = heroSpec.startingBombs
            ),
            clouds = clouds,
            islands = islands,
            bannerText = "SECTOR 1 • ${heroSpec.code}",
            bannerSubtext = lvl.codename.uppercase(),
            bannerTimer = 2.0f,
            bannerIsGold = true
        )
    }

    fun reset(newHeroSpec: HeroPlaneSpec = heroSpec): GameSnapshot {
        heroSpec = newHeroSpec
        nextEntityId = 1
        spawnTimer = 0.45f
        waveCounter = 0
        miniBossSpawned = false
        finalBossSpawned = false
        finishedEmitted = false
        useDragTarget = false
        targetPlayerX = 0.5f
        targetPlayerY = 0.80f
        state = createInitialState()
        return state
    }

    fun setPaused(paused: Boolean): GameSnapshot {
        if (state.phase == GamePhase.PLAYING && paused) {
            state = state.copy(phase = GamePhase.PAUSED)
        } else if (state.phase == GamePhase.PAUSED && !paused) {
            state = state.copy(phase = GamePhase.PLAYING)
        }
        return state
    }

    fun movePlayerByDelta(dxNorm: Float, dyNorm: Float) {
        if (state.phase != GamePhase.PLAYING) return
        val baseX = if (useDragTarget) targetPlayerX else state.player.x
        val baseY = if (useDragTarget) targetPlayerY else state.player.y
        targetPlayerX = (baseX + dxNorm).coerceIn(0.07f, 0.93f)
        targetPlayerY = (baseY + dyNorm).coerceIn(0.14f, 0.91f)
        useDragTarget = true
    }

    fun triggerEmpLoop(): GameSnapshot {
        if (state.phase != GamePhase.PLAYING) return state
        val p = state.player
        if (p.bombs <= 0 || p.loopTimer > 0f) return state

        onSoundEvent(SoundTrigger.EMP)
        onHapticEvent(true)

        val newShockwaves = state.shockwaves + Shockwave(
            x = p.x,
            y = p.y,
            radius = 0.04f,
            maxRadius = 1.05f,
            life = 0.55f,
            maxLife = 0.55f,
            isGold = true
        )

        val clearedBullets = state.bullets.filter { !it.fromPlayer }
        val newParticles = state.particles.toMutableList()
        for (b in clearedBullets.take(36)) {
            newParticles.add(
                Particle(
                    x = b.x, y = b.y,
                    vx = (Random.nextFloat() - 0.5f) * 0.25f,
                    vy = (Random.nextFloat() - 0.5f) * 0.25f,
                    radius = 0.008f, life = 0.35f, maxLife = 0.35f, colorKey = 2
                )
            )
        }

        val damagedEnemies = mutableListOf<Enemy>()
        var scoreGain = 0
        var killsGain = 0
        var miniBossDefeated = false
        var finalBossDefeated = false
        val newCallouts = state.callouts.toMutableList()

        for (e in state.enemies) {
            val dmg = when (e.type) {
                EnemyType.BOSS -> 18
                EnemyType.MINI_BOSS -> 16
                else -> 10
            }
            val hpLeft = e.hp - dmg
            if (hpLeft <= 0) {
                scoreGain += e.scoreValue
                killsGain++
                if (e.type == EnemyType.MINI_BOSS) miniBossDefeated = true
                if (e.type == EnemyType.BOSS) finalBossDefeated = true
                spawnExplosionParticles(newParticles, e.x, e.y, heavy = e.type != EnemyType.SCOUT, violet = e.type == EnemyType.MINI_BOSS)
                newCallouts.add(
                    FloatingCallout("${e.ticker} +${e.scoreValue}", e.x, e.y, 0.75f, 0.75f, isGold = e.type == EnemyType.BOSS || e.type == EnemyType.MINI_BOSS)
                )
            } else {
                damagedEnemies.add(e.copy(hp = hpLeft, hitFlash = 0.2f))
            }
        }

        state = state.copy(
            player = p.copy(bombs = p.bombs - 1, loopTimer = 0.75f, invulnTimer = maxOf(p.invulnTimer, 1.4f)),
            bullets = state.bullets.filter { it.fromPlayer },
            enemies = damagedEnemies,
            shockwaves = newShockwaves,
            particles = newParticles.takeLast(140),
            callouts = newCallouts.takeLast(20),
            score = state.score + scoreGain,
            levelKills = state.levelKills + killsGain,
            totalEnemiesDestroyed = state.totalEnemiesDestroyed + killsGain,
            screenShake = 0.022f,
            bannerText = "XEM EMP LOOP",
            bannerSubtext = "FIREWALL CLEARED",
            bannerTimer = 0.9f,
            bannerIsGold = true
        )

        if (finalBossDefeated) {
            handleVictory()
        } else if (miniBossDefeated) {
            advanceToNextSector()
        } else {
            checkLevelProgression()
        }
        return state
    }

    fun step(rawDt: Float): GameSnapshot {
        val dt = rawDt.coerceIn(0.001f, 0.05f)
        if (state.phase != GamePhase.PLAYING) return state

        val elapsed = state.elapsedTime + dt
        val propPhase = (state.propPhase + dt * 38f) % (2f * PI.toFloat())
        val oceanSpeed = 0.22f + state.level * 0.03f
        val oceanOffset = (state.oceanOffset + dt * oceanSpeed) % 1f

        val clouds = state.clouds.map { c ->
            val ny = c.y + dt * c.speed
            if (ny > 1.15f) c.copy(y = -0.15f, x = Random.nextFloat()) else c.copy(y = ny)
        }
        val islands = state.islands.map { isl ->
            val ny = isl.y + dt * isl.speed
            if (ny > 1.18f) isl.copy(y = -0.18f, x = 0.1f + Random.nextFloat() * 0.8f, seed = Random.nextInt(1000))
            else isl.copy(y = ny)
        }

        // Player movement & banking
        var p = state.player
        val nextX: Float
        val nextY: Float
        if (useDragTarget) {
            val lerp = (dt * 18f).coerceAtMost(1f)
            nextX = p.x + (targetPlayerX - p.x) * lerp
            nextY = p.y + (targetPlayerY - p.y) * lerp
        } else {
            nextX = p.x
            nextY = p.y
        }
        val vx = (nextX - p.x) / dt
        val targetBank = (vx * 0.32f).coerceIn(-1f, 1f)
        val bank = p.bank + (targetBank - p.bank) * (dt * 12f).coerceAtMost(1f)

        p = p.copy(
            x = nextX.coerceIn(0.07f, 0.93f),
            y = nextY.coerceIn(0.14f, 0.91f),
            vx = vx,
            bank = bank,
            invulnTimer = (p.invulnTimer - dt).coerceAtLeast(0f),
            loopTimer = (p.loopTimer - dt).coerceAtLeast(0f),
            fireCooldown = (p.fireCooldown - dt).coerceAtLeast(0f)
        )

        val bullets = state.bullets.toMutableList()
        if (p.fireCooldown <= 0f && p.loopTimer <= 0.15f) {
            firePlayerWeapon(p, bullets)
            val baseCd = when {
                p.weaponLevel >= 4 -> 0.125f
                p.weaponLevel == 3 -> 0.135f
                else -> 0.15f
            }
            p = p.copy(fireCooldown = baseCd / heroSpec.fireRateScale)
            onSoundEvent(SoundTrigger.SHOT)
        }

        // Spawning enemies / ETH-NODE mini-boss / BTC-TITAN flagship
        val lvlDef = CAMPAIGN_LEVELS.getOrElse(state.level - 1) { CAMPAIGN_LEVELS.last() }
        val enemies = state.enemies.toMutableList()
        spawnTimer -= dt
        if (lvlDef.hasMiniBoss && state.levelKills >= lvlDef.targetKills && !miniBossSpawned) {
            spawnMiniBoss(enemies)
            miniBossSpawned = true
            state = state.copy(
                bannerText = "ALERT: ETH-NODE",
                bannerSubtext = "SMART FORTRESS DETECTED",
                bannerTimer = 2.4f,
                bannerIsGold = false
            )
            onHapticEvent(true)
        } else if (lvlDef.hasFinalBoss && state.levelKills >= lvlDef.targetKills && !finalBossSpawned) {
            spawnFinalBoss(enemies)
            finalBossSpawned = true
            state = state.copy(
                bannerText = "ALERT: BTC-TITAN",
                bannerSubtext = "APEX FLAGSHIP INBOUND",
                bannerTimer = 2.6f,
                bannerIsGold = true
            )
            onHapticEvent(true)
        } else if (spawnTimer <= 0f && (!lvlDef.hasMiniBoss || !miniBossSpawned) && (!lvlDef.hasFinalBoss || !finalBossSpawned)) {
            spawnEnemyWave(lvlDef, enemies)
            spawnTimer = lvlDef.spawnInterval * (0.85f + Random.nextFloat() * 0.35f)
        }

        // Move bullets
        val movedBullets = ArrayList<Bullet>(bullets.size)
        for (b in bullets) {
            val bx = b.x + b.vx * dt
            val by = b.y + b.vy * dt
            if (bx in -0.08f..1.08f && by in -0.08f..1.10f) {
                movedBullets.add(b.copy(x = bx, y = by))
            }
        }

        // Move enemies & fire
        val updatedEnemies = ArrayList<Enemy>(enemies.size)
        val enemyNewBullets = mutableListOf<Bullet>()
        for (e in enemies) {
            val age = e.age + dt
            val hitFlash = (e.hitFlash - dt).coerceAtLeast(0f)
            var ex = e.x
            var ey = e.y
            var evx = e.vx
            var evy = e.vy
            var ft = e.fireTimer - dt

            when (e.type) {
                EnemyType.SCOUT -> {
                    ex = e.baseX + sin(age * 3.1f + e.phaseOffset) * 0.13f
                    ey += evy * dt
                }
                EnemyType.BOMBER -> {
                    ex += evx * dt
                    if (ex < 0.12f || ex > 0.88f) evx = -evx
                    ey += evy * dt
                }
                EnemyType.GUNSHIP -> {
                    ex = (e.baseX + sin(age * 2.1f + e.phaseOffset) * 0.22f).coerceIn(0.10f, 0.90f)
                    ey = if (ey < 0.28f) ey + evy * dt else ey + evy * 0.25f * dt
                }
                EnemyType.MINI_BOSS -> {
                    if (ey < 0.22f) {
                        ey += 0.13f * dt
                    } else {
                        ex = 0.5f + sin(age * 1.15f) * 0.28f
                        ey = 0.22f + cos(age * 2.1f) * 0.04f
                    }
                }
                EnemyType.BOSS -> {
                    if (ey < 0.20f) {
                        ey += 0.11f * dt
                    } else {
                        ex = 0.5f + sin(age * 0.85f) * 0.24f
                        ey = 0.20f + sin(age * 1.4f) * 0.025f
                    }
                }
            }

            if (ft <= 0f && ey > 0.04f && ey < 0.85f) {
                ft = fireEnemyWeapon(e.copy(x = ex, y = ey), p, enemyNewBullets, state.level)
            }

            if (ey < 1.15f) {
                updatedEnemies.add(
                    e.copy(x = ex, y = ey, vx = evx, vy = evy, fireTimer = ft, age = age, hitFlash = hitFlash)
                )
            }
        }
        movedBullets.addAll(enemyNewBullets)

        // Collisions: Player bullets -> Enemies
        val particles = state.particles.toMutableList()
        val shockwaves = state.shockwaves.toMutableList()
        val callouts = state.callouts.toMutableList()
        val powerUps = state.powerUps.toMutableList()

        val survivingBullets = ArrayList<Bullet>(movedBullets.size)
        val enemyHits = IntArray(updatedEnemies.size)
        val deadEnemyIndices = HashSet<Int>()
        var scoreGain = 0
        var combo = state.combo
        var comboTimer = (state.comboTimer - dt).coerceAtLeast(0f)
        if (comboTimer <= 0f && combo > 1) combo = 1
        var killsGain = 0
        var screenShake = (state.screenShake - dt * 0.06f).coerceAtLeast(0f)
        var miniBossDefeated = false
        var finalBossDefeated = false

        for (b in movedBullets) {
            if (!b.fromPlayer) {
                survivingBullets.add(b)
                continue
            }
            var hit = false
            for (i in updatedEnemies.indices) {
                if (deadEnemyIndices.contains(i)) continue
                val e = updatedEnemies[i]
                if (hypot(b.x - e.x, b.y - e.y) <= e.radius + b.radius) {
                    hit = true
                    enemyHits[i] += b.damage
                    particles.add(
                        Particle(
                            x = b.x, y = b.y,
                            vx = (Random.nextFloat() - 0.5f) * 0.2f,
                            vy = -0.1f + Random.nextFloat() * 0.1f,
                            radius = 0.008f, life = 0.16f, maxLife = 0.16f, colorKey = 0
                        )
                    )
                    if (e.hp - enemyHits[i] <= 0) {
                        deadEnemyIndices.add(i)
                        val isBossTier = e.type == EnemyType.BOSS || e.type == EnemyType.MINI_BOSS
                        val isHeavy = e.type != EnemyType.SCOUT
                        val earned = e.scoreValue * combo
                        scoreGain += earned
                        killsGain++
                        combo = (combo + 1).coerceAtMost(8)
                        comboTimer = 2.6f
                        spawnExplosionParticles(particles, e.x, e.y, heavy = isHeavy, violet = e.type == EnemyType.MINI_BOSS)
                        shockwaves.add(
                            Shockwave(
                                x = e.x, y = e.y,
                                radius = 0.02f,
                                maxRadius = if (isBossTier) 0.45f else if (isHeavy) 0.16f else 0.10f,
                                life = if (isBossTier) 0.65f else 0.28f,
                                maxLife = if (isBossTier) 0.65f else 0.28f,
                                isGold = e.type == EnemyType.BOSS
                            )
                        )
                        callouts.add(
                            FloatingCallout(
                                text = "${e.ticker} +$earned",
                                x = e.x, y = e.y,
                                life = 0.78f, maxLife = 0.78f,
                                isGold = isHeavy || combo >= 4
                            )
                        )
                        if (isHeavy) screenShake = maxOf(screenShake, if (isBossTier) 0.03f else 0.012f)
                        onSoundEvent(if (isHeavy) SoundTrigger.EXPLODE_HEAVY else SoundTrigger.EXPLODE)
                        maybeDropPowerUp(e, powerUps)
                        if (e.type == EnemyType.MINI_BOSS) miniBossDefeated = true
                        if (e.type == EnemyType.BOSS) finalBossDefeated = true
                    }
                    break
                }
            }
            if (!hit) survivingBullets.add(b)
        }

        val finalEnemies = mutableListOf<Enemy>()
        for (i in updatedEnemies.indices) {
            if (deadEnemyIndices.contains(i)) continue
            val e = updatedEnemies[i]
            val dmg = enemyHits[i]
            finalEnemies.add(if (dmg > 0) e.copy(hp = e.hp - dmg, hitFlash = 0.09f) else e)
        }

        // Collisions: Enemy bullets & ships -> Player
        val postHitBullets = ArrayList<Bullet>(survivingBullets.size)
        var playerHit = false
        for (b in survivingBullets) {
            if (b.fromPlayer) {
                postHitBullets.add(b)
                continue
            }
            if (p.invulnTimer <= 0f && p.loopTimer <= 0f && hypot(b.x - p.x, b.y - p.y) < b.radius + 0.024f) {
                playerHit = true
            } else {
                postHitBullets.add(b)
            }
        }
        if (!playerHit && p.invulnTimer <= 0f && p.loopTimer <= 0f) {
            for (e in finalEnemies) {
                if (hypot(e.x - p.x, e.y - p.y) < e.radius * 0.76f + 0.025f) {
                    playerHit = true
                    break
                }
            }
        }

        if (playerHit) {
            if (p.hasShield) {
                p = p.copy(hasShield = false, invulnTimer = 1.6f)
                shockwaves.add(Shockwave(p.x, p.y, 0.03f, 0.22f, 0.35f, 0.35f, isGold = false))
                callouts.add(FloatingCallout("SHIELD BREAK", p.x, p.y - 0.05f, 0.9f, 0.9f, isGold = false))
                screenShake = 0.014f
                onSoundEvent(SoundTrigger.HIT)
                onHapticEvent(true)
            } else {
                p = p.copy(
                    lives = p.lives - 1,
                    invulnTimer = 2.2f,
                    weaponLevel = (p.weaponLevel - 1).coerceAtLeast(1)
                )
                combo = 1
                comboTimer = 0f
                spawnExplosionParticles(particles, p.x, p.y, heavy = true, violet = false)
                shockwaves.add(Shockwave(p.x, p.y, 0.03f, 0.26f, 0.4f, 0.4f, isGold = false))
                screenShake = 0.022f
                onSoundEvent(SoundTrigger.HIT)
                onHapticEvent(true)
            }
        }

        // Power-up pickups
        var medalsGain = 0
        val remainingPowerUps = mutableListOf<PowerUp>()
        for (pu in powerUps) {
            val ny = pu.y + pu.vy * dt
            if (hypot(pu.x - p.x, ny - p.y) < 0.072f) {
                onSoundEvent(SoundTrigger.POWERUP)
                onHapticEvent(false)
                when (pu.type) {
                    PowerUpType.WEAPON -> {
                        p = p.copy(weaponLevel = (p.weaponLevel + 1).coerceAtMost(4))
                        callouts.add(FloatingCallout("XEM FIRE LV.${p.weaponLevel}", p.x, p.y - 0.06f, 0.95f, 0.95f, isGold = true))
                        scoreGain += 150
                    }
                    PowerUpType.SHIELD -> {
                        p = p.copy(hasShield = true)
                        callouts.add(FloatingCallout("SHIELD ON", p.x, p.y - 0.06f, 0.95f, 0.95f, isGold = false))
                        scoreGain += 150
                    }
                    PowerUpType.BOMB -> {
                        p = p.copy(bombs = (p.bombs + 1).coerceAtMost(5))
                        callouts.add(FloatingCallout("+1 EMP LOOP", p.x, p.y - 0.06f, 0.95f, 0.95f, isGold = false))
                        scoreGain += 200
                    }
                    PowerUpType.XEM_MEDAL -> {
                        medalsGain++
                        scoreGain += 500
                        callouts.add(FloatingCallout("XEM STAR +500", p.x, p.y - 0.06f, 0.95f, 0.95f, isGold = true))
                    }
                }
                spawnMedalParticles(particles, pu.x, ny)
            } else if (ny < 1.08f) {
                remainingPowerUps.add(pu.copy(y = ny, age = pu.age + dt))
            }
        }

        // Particles, shockwaves, callouts
        val nextParticles = particles.mapNotNull { pt ->
            val life = pt.life - dt
            if (life <= 0f) null
            else pt.copy(x = pt.x + pt.vx * dt, y = pt.y + pt.vy * dt, life = life)
        }.takeLast(140)

        val nextShockwaves = shockwaves.mapNotNull { sw ->
            val life = sw.life - dt
            if (life <= 0f) null
            else sw.copy(life = life, radius = sw.maxRadius * (1f - life / sw.maxLife))
        }

        val nextCallouts = callouts.mapNotNull { c ->
            val life = c.life - dt
            if (life <= 0f) null
            else c.copy(y = c.y - 0.075f * dt, life = life)
        }.takeLast(18)

        val nextBannerTimer = (state.bannerTimer - dt).coerceAtLeast(0f)
        val activeBoss = finalEnemies.firstOrNull { it.type == EnemyType.BOSS || it.type == EnemyType.MINI_BOSS }

        state = state.copy(
            score = state.score + scoreGain,
            levelKills = state.levelKills + killsGain,
            totalEnemiesDestroyed = state.totalEnemiesDestroyed + killsGain,
            xemMedalsCollected = state.xemMedalsCollected + medalsGain,
            combo = combo,
            comboTimer = comboTimer,
            player = p,
            bullets = postHitBullets,
            enemies = finalEnemies,
            powerUps = remainingPowerUps,
            particles = nextParticles,
            shockwaves = nextShockwaves,
            callouts = nextCallouts,
            clouds = clouds,
            islands = islands,
            oceanOffset = oceanOffset,
            screenShake = screenShake,
            bannerTimer = nextBannerTimer,
            bannerText = if (nextBannerTimer > 0f) state.bannerText else null,
            bannerSubtext = if (nextBannerTimer > 0f) state.bannerSubtext else null,
            bossTicker = activeBoss?.ticker,
            bossHpRatio = activeBoss?.let { (it.hp.toFloat() / it.maxHp.toFloat()).coerceIn(0f, 1f) },
            propPhase = propPhase,
            elapsedTime = elapsed
        )

        if (p.lives <= 0) {
            handleGameOver()
        } else if (finalBossDefeated) {
            handleVictory()
        } else if (miniBossDefeated) {
            advanceToNextSector()
        } else {
            checkLevelProgression()
        }

        return state
    }

    private fun checkLevelProgression() {
        val lvlDef = CAMPAIGN_LEVELS.getOrElse(state.level - 1) { return }
        if (!lvlDef.hasMiniBoss && !lvlDef.hasFinalBoss && state.levelKills >= lvlDef.targetKills) {
            advanceToNextSector()
        }
    }

    private fun advanceToNextSector() {
        if (state.level >= CAMPAIGN_LEVELS.size) return
        val newLevel = state.level + 1
        val nextDef = CAMPAIGN_LEVELS[newLevel - 1]
        state = state.copy(
            level = newLevel,
            levelCodename = nextDef.codename,
            levelKills = 0,
            levelTargetKills = nextDef.targetKills,
            score = state.score + 1000,
            bannerText = "SECTOR $newLevel CLEAR BONUS +1000",
            bannerSubtext = nextDef.codename.uppercase(),
            bannerTimer = 2.4f,
            bannerIsGold = true
        )
        onSoundEvent(SoundTrigger.LEVEL_UP)
        onHapticEvent(true)
    }

    private fun handleVictory() {
        if (finishedEmitted) return
        finishedEmitted = true
        val bonusScore = 5000 + state.player.lives * 1000
        val finalScore = state.score + bonusScore
        state = state.copy(
            phase = GamePhase.VICTORY,
            score = finalScore,
            bannerText = "BTC-TITAN DEFEATED!",
            bannerSubtext = "XEM RULES THE SKIES",
            bannerTimer = 4f,
            bannerIsGold = true
        )
        onSoundEvent(SoundTrigger.LEVEL_UP)
        onHapticEvent(true)
        onGameFinished(finalScore, state.level, true, state.totalEnemiesDestroyed, state.xemMedalsCollected, heroSpec.code)
    }

    private fun handleGameOver() {
        if (finishedEmitted) return
        finishedEmitted = true
        state = state.copy(phase = GamePhase.GAME_OVER)
        onGameFinished(state.score, state.level, false, state.totalEnemiesDestroyed, state.xemMedalsCollected, heroSpec.code)
    }

    private fun firePlayerWeapon(p: PlayerState, bullets: MutableList<Bullet>) {
        val baseVy = -1.20f
        val y = p.y - 0.045f
        val isGoldShot = heroSpec.id == "xem_02"
        val shotKey = if (isGoldShot) 1 else 0
        when (p.weaponLevel) {
            1 -> {
                bullets.add(Bullet(nextEntityId++, p.x - 0.016f, y, 0f, baseVy, true, damage = 1, radius = 0.010f, colorKey = shotKey))
                bullets.add(Bullet(nextEntityId++, p.x + 0.016f, y, 0f, baseVy, true, damage = 1, radius = 0.010f, colorKey = shotKey))
            }
            2 -> {
                bullets.add(Bullet(nextEntityId++, p.x, y - 0.012f, 0f, baseVy * 1.05f, true, damage = 2, radius = 0.012f, isHeavy = true, colorKey = 1))
                bullets.add(Bullet(nextEntityId++, p.x - 0.030f, y + 0.008f, -0.07f, baseVy, true, damage = 1, radius = 0.009f, colorKey = shotKey))
                bullets.add(Bullet(nextEntityId++, p.x + 0.030f, y + 0.008f, 0.07f, baseVy, true, damage = 1, radius = 0.009f, colorKey = shotKey))
            }
            3 -> {
                bullets.add(Bullet(nextEntityId++, p.x - 0.016f, y - 0.008f, 0f, baseVy * 1.08f, true, damage = 2, radius = 0.011f, isHeavy = true, colorKey = 1))
                bullets.add(Bullet(nextEntityId++, p.x + 0.016f, y - 0.008f, 0f, baseVy * 1.08f, true, damage = 2, radius = 0.011f, isHeavy = true, colorKey = 1))
                bullets.add(Bullet(nextEntityId++, p.x - 0.038f, y + 0.01f, -0.18f, baseVy * 0.96f, true, damage = 1, radius = 0.009f, colorKey = shotKey))
                bullets.add(Bullet(nextEntityId++, p.x + 0.038f, y + 0.01f, 0.18f, baseVy * 0.96f, true, damage = 1, radius = 0.009f, colorKey = shotKey))
            }
            else -> {
                bullets.add(Bullet(nextEntityId++, p.x, y - 0.012f, 0f, baseVy * 1.12f, true, damage = 2, radius = 0.013f, isHeavy = true, colorKey = 1))
                bullets.add(Bullet(nextEntityId++, p.x - 0.025f, y, -0.09f, baseVy * 1.06f, true, damage = 2, radius = 0.010f, isHeavy = true, colorKey = 1))
                bullets.add(Bullet(nextEntityId++, p.x + 0.025f, y, 0.09f, baseVy * 1.06f, true, damage = 2, radius = 0.010f, isHeavy = true, colorKey = 1))
                bullets.add(Bullet(nextEntityId++, p.x - 0.044f, y + 0.012f, -0.26f, baseVy * 0.94f, true, damage = 1, radius = 0.009f, colorKey = shotKey))
                bullets.add(Bullet(nextEntityId++, p.x + 0.044f, y + 0.012f, 0.26f, baseVy * 0.94f, true, damage = 1, radius = 0.009f, colorKey = shotKey))
            }
        }
    }

    private fun spawnEnemyWave(lvl: LevelDefinition, enemies: MutableList<Enemy>) {
        if (enemies.size > 14) return
        waveCounter++
        val roll = Random.nextFloat()
        when {
            lvl.number >= 3 && roll < 0.24f -> {
                val x = 0.22f + Random.nextFloat() * 0.56f
                val ticker = GUNSHIP_TICKERS.random()
                enemies.add(
                    Enemy(
                        id = nextEntityId++,
                        type = EnemyType.GUNSHIP,
                        ticker = ticker,
                        x = x, y = -0.08f,
                        vx = 0f, vy = 0.22f,
                        hp = 6 + lvl.number,
                        maxHp = 6 + lvl.number,
                        radius = 0.052f,
                        fireTimer = 0.9f,
                        baseX = x,
                        phaseOffset = Random.nextFloat() * 6f,
                        scoreValue = 350
                    )
                )
            }
            lvl.number >= 2 && roll < 0.50f -> {
                val count = if (lvl.number >= 4) 2 else 1
                val ticker = BOMBER_TICKERS.random()
                for (i in 0 until count) {
                    val x = 0.2f + Random.nextFloat() * 0.6f
                    enemies.add(
                        Enemy(
                            id = nextEntityId++,
                            type = EnemyType.BOMBER,
                            ticker = ticker,
                            x = x, y = -0.08f - i * 0.09f,
                            vx = if (Random.nextBoolean()) 0.14f else -0.14f,
                            vy = 0.16f + lvl.number * 0.015f,
                            hp = 4 + lvl.number,
                            maxHp = 4 + lvl.number,
                            radius = 0.046f,
                            fireTimer = 0.8f + i * 0.35f,
                            scoreValue = 220
                        )
                    )
                }
            }
            else -> {
                val center = 0.20f + Random.nextFloat() * 0.60f
                val count = if (waveCounter % 3 == 0) 3 else 2
                val ticker = SCOUT_TICKERS.random()
                for (i in 0 until count) {
                    val offsetX = (i - (count - 1) / 2f) * 0.13f
                    val baseX = (center + offsetX).coerceIn(0.12f, 0.88f)
                    enemies.add(
                        Enemy(
                            id = nextEntityId++,
                            type = EnemyType.SCOUT,
                            ticker = ticker,
                            x = baseX, y = -0.06f - i * 0.065f,
                            vx = 0f, vy = 0.25f + lvl.number * 0.025f,
                            hp = 1 + (lvl.number / 3),
                            maxHp = 1 + (lvl.number / 3),
                            radius = 0.033f,
                            fireTimer = 0.9f + Random.nextFloat() * 0.9f,
                            baseX = baseX,
                            phaseOffset = i * 0.7f,
                            scoreValue = 100
                        )
                    )
                }
            }
        }
    }

    private fun spawnMiniBoss(enemies: MutableList<Enemy>) {
        enemies.add(
            Enemy(
                id = nextEntityId++,
                type = EnemyType.MINI_BOSS,
                ticker = "ETH-NODE",
                x = 0.5f,
                y = -0.14f,
                vx = 0f,
                vy = 0.09f,
                hp = 72,
                maxHp = 72,
                radius = 0.095f,
                fireTimer = 1.1f,
                scoreValue = 2500
            )
        )
    }

    private fun spawnFinalBoss(enemies: MutableList<Enemy>) {
        enemies.add(
            Enemy(
                id = nextEntityId++,
                type = EnemyType.BOSS,
                ticker = "BTC-TITAN",
                x = 0.5f,
                y = -0.16f,
                vx = 0f,
                vy = 0.08f,
                hp = 145,
                maxHp = 145,
                radius = 0.125f,
                fireTimer = 1.1f,
                scoreValue = 5000
            )
        )
    }

    private fun fireEnemyWeapon(
        e: Enemy,
        p: PlayerState,
        out: MutableList<Bullet>,
        level: Int
    ): Float {
        val speed = 0.37f + level * 0.04f
        return when (e.type) {
            EnemyType.SCOUT -> {
                out.add(Bullet(nextEntityId++, e.x, e.y + 0.03f, 0f, speed, false, radius = 0.011f, colorKey = 0))
                1.8f + Random.nextFloat() * 0.8f
            }
            EnemyType.BOMBER -> {
                out.add(Bullet(nextEntityId++, e.x - 0.025f, e.y + 0.035f, -0.06f, speed * 0.95f, false, radius = 0.012f, colorKey = 0))
                out.add(Bullet(nextEntityId++, e.x + 0.025f, e.y + 0.035f, 0.06f, speed * 0.95f, false, radius = 0.012f, colorKey = 0))
                1.45f + Random.nextFloat() * 0.5f
            }
            EnemyType.GUNSHIP -> {
                val dx = p.x - e.x
                val dy = p.y - e.y
                val len = hypot(dx, dy).coerceAtLeast(0.01f)
                val ux = dx / len
                val uy = dy / len
                out.add(Bullet(nextEntityId++, e.x, e.y + 0.04f, ux * speed * 1.1f, uy * speed * 1.1f, false, radius = 0.013f, isHeavy = true, colorKey = 3))
                out.add(Bullet(nextEntityId++, e.x - 0.03f, e.y + 0.03f, (ux - 0.18f) * speed, uy * speed, false, radius = 0.010f, colorKey = 3))
                out.add(Bullet(nextEntityId++, e.x + 0.03f, e.y + 0.03f, (ux + 0.18f) * speed, uy * speed, false, radius = 0.010f, colorKey = 3))
                1.5f
            }
            EnemyType.MINI_BOSS -> {
                val count = 8
                for (i in 0 until count) {
                    val ang = (2.0 * PI / count) * i + e.age * 0.8f
                    out.add(
                        Bullet(
                            nextEntityId++,
                            e.x, e.y,
                            cos(ang).toFloat() * (speed * 0.88f),
                            sin(ang).toFloat() * (speed * 0.88f),
                            false,
                            radius = 0.013f,
                            isHeavy = true,
                            colorKey = 2
                        )
                    )
                }
                1.35f
            }
            EnemyType.BOSS -> {
                val rage = e.hp < e.maxHp / 2
                val fanCount = if (rage) 7 else 5
                for (i in 0 until fanCount) {
                    val spread = (i - (fanCount - 1) / 2f) * 0.24f
                    val angle = (PI / 2.0) + spread
                    out.add(
                        Bullet(
                            nextEntityId++,
                            e.x, e.y + 0.07f,
                            cos(angle).toFloat() * (speed * 0.98f),
                            sin(angle).toFloat() * (speed * 0.98f),
                            false,
                            radius = 0.014f,
                            isHeavy = true,
                            colorKey = 1
                        )
                    )
                }
                if (rage) {
                    out.add(Bullet(nextEntityId++, e.x - 0.09f, e.y + 0.04f, -0.05f, speed * 1.15f, false, radius = 0.013f, colorKey = 1))
                    out.add(Bullet(nextEntityId++, e.x + 0.09f, e.y + 0.04f, 0.05f, speed * 1.15f, false, radius = 0.013f, colorKey = 1))
                }
                if (rage) 0.92f else 1.25f
            }
        }
    }

    private fun maybeDropPowerUp(e: Enemy, out: MutableList<PowerUp>) {
        if (e.type == EnemyType.BOSS || e.type == EnemyType.MINI_BOSS) return
        val chance = when (e.type) {
            EnemyType.SCOUT -> 0.16f
            EnemyType.BOMBER -> 0.44f
            EnemyType.GUNSHIP -> 0.65f
            else -> 0f
        }
        if (Random.nextFloat() > chance) return
        val r = Random.nextFloat()
        val type = when {
            r < 0.36f -> PowerUpType.WEAPON
            r < 0.60f -> PowerUpType.SHIELD
            r < 0.78f -> PowerUpType.BOMB
            else -> PowerUpType.XEM_MEDAL
        }
        out.add(PowerUp(nextEntityId++, type, e.x, e.y))
    }

    private fun spawnExplosionParticles(out: MutableList<Particle>, x: Float, y: Float, heavy: Boolean, violet: Boolean) {
        val count = if (heavy) 22 else 12
        for (i in 0 until count) {
            val angle = Random.nextFloat() * 2f * PI.toFloat()
            val spd = (if (heavy) 0.08f else 0.05f) + Random.nextFloat() * (if (heavy) 0.34f else 0.22f)
            val colorKey = when {
                violet && i % 2 == 0 -> 5
                i % 4 == 0 -> 3
                i % 3 == 0 -> 1
                i % 2 == 0 -> 0
                else -> 4
            }
            out.add(
                Particle(
                    x = x, y = y,
                    vx = cos(angle) * spd,
                    vy = sin(angle) * spd,
                    radius = (if (heavy) 0.014f else 0.010f) * (0.5f + Random.nextFloat()),
                    life = 0.28f + Random.nextFloat() * 0.26f,
                    maxLife = 0.54f,
                    colorKey = colorKey
                )
            )
        }
    }

    private fun spawnMedalParticles(out: MutableList<Particle>, x: Float, y: Float) {
        for (i in 0 until 10) {
            val angle = Random.nextFloat() * 2f * PI.toFloat()
            val spd = 0.06f + Random.nextFloat() * 0.16f
            out.add(
                Particle(
                    x = x, y = y,
                    vx = cos(angle) * spd,
                    vy = sin(angle) * spd,
                    radius = 0.009f,
                    life = 0.35f,
                    maxLife = 0.35f,
                    colorKey = if (i % 2 == 0) 0 else 2
                )
            )
        }
    }
}
