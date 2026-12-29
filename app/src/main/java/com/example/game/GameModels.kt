package com.example.game

enum class GamePhase {
    PLAYING,
    PAUSED,
    GAME_OVER,
    VICTORY
}

enum class EnemyType {
    SCOUT,
    BOMBER,
    GUNSHIP,
    MINI_BOSS,
    BOSS
}

enum class PowerUpType {
    WEAPON,
    SHIELD,
    BOMB,
    XEM_MEDAL
}

data class HeroPlaneSpec(
    val id: String,
    val code: String,
    val name: String,
    val role: String,
    val startingLives: Int,
    val startingWeaponLevel: Int,
    val startingShield: Boolean,
    val startingBombs: Int,
    val fireRateScale: Float,
    val unlockBestScore: Int,
    val firepowerRating: Int, // 1..5
    val armorRating: Int,     // 1..5
    val agilityRating: Int    // 1..5
)

val HERO_PLANES = listOf(
    HeroPlaneSpec(
        id = "xem_01",
        code = "XEM-01",
        name = "Harvester",
        role = "Stealth Interceptor",
        startingLives = 3,
        startingWeaponLevel = 1,
        startingShield = false,
        startingBombs = 2,
        fireRateScale = 1.0f,
        unlockBestScore = 0,
        firepowerRating = 3,
        armorRating = 3,
        agilityRating = 5
    ),
    HeroPlaneSpec(
        id = "xem_02",
        code = "XEM-02",
        name = "Mosaic",
        role = "Solar Pulse Striker",
        startingLives = 3,
        startingWeaponLevel = 2,
        startingShield = false,
        startingBombs = 2,
        fireRateScale = 1.12f,
        unlockBestScore = 2500,
        firepowerRating = 5,
        armorRating = 3,
        agilityRating = 4
    ),
    HeroPlaneSpec(
        id = "xem_03",
        code = "XEM-03",
        name = "Nemesis",
        role = "Orbital Vanguard",
        startingLives = 4,
        startingWeaponLevel = 2,
        startingShield = true,
        startingBombs = 3,
        fireRateScale = 1.06f,
        unlockBestScore = 7500,
        firepowerRating = 4,
        armorRating = 5,
        agilityRating = 4
    )
)

fun findHeroPlane(id: String): HeroPlaneSpec =
    HERO_PLANES.firstOrNull { it.id == id } ?: HERO_PLANES.first()

data class CryptoEnemyIntel(
    val ticker: String,
    val title: String,
    val enemyClass: String,
    val type: EnemyType,
    val pattern: String,
    val scoreText: String
)

val CRYPTO_FLEET_INTEL = listOf(
    CryptoEnemyIntel("DOGE / SHIB / PEPE", "Meme Swarm", "Razor Drone", EnemyType.SCOUT, "High-speed weaving dive formations", "100 pts"),
    CryptoEnemyIntel("LTC / XRP / ADA", "Legacy Heavy", "Twin-Hull Bomber", EnemyType.BOMBER, "Horizontal sweep + dual plasma bolts", "220 pts"),
    CryptoEnemyIntel("SOL / AVAX / DOT", "Hyper Aces", "Cyber Delta Jet", EnemyType.GUNSHIP, "Aimed triple burst + flank weave", "350 pts"),
    CryptoEnemyIntel("ETH-NODE", "Holo Core", "Sector 3 Mini-Boss", EnemyType.MINI_BOSS, "Rotating 8-way diamond ring blasts", "2,500 pts"),
    CryptoEnemyIntel("BTC-TITAN", "Orbital Apex", "Sector 5 Flagship Boss", EnemyType.BOSS, "7-way plasma fans + Phase 2 overdrive", "5,000 pts")
)

val SCOUT_TICKERS = listOf("DOGE", "SHIB", "PEPE", "BONK")
val BOMBER_TICKERS = listOf("LTC", "XRP", "ADA", "TRX")
val GUNSHIP_TICKERS = listOf("SOL", "AVAX", "DOT", "NEAR")

data class PlayerState(
    val planeId: String = "xem_01",
    val planeCode: String = "XEM-01",
    val x: Float = 0.5f,
    val y: Float = 0.80f,
    val vx: Float = 0f,
    val bank: Float = 0f,
    val lives: Int = 3,
    val maxLives: Int = 3,
    val weaponLevel: Int = 1,
    val hasShield: Boolean = false,
    val bombs: Int = 2,
    val invulnTimer: Float = 1.5f,
    val loopTimer: Float = 0f,
    val fireCooldown: Float = 0f
)

data class Bullet(
    val id: Int,
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val fromPlayer: Boolean,
    val damage: Int = 1,
    val radius: Float = 0.011f,
    val isHeavy: Boolean = false,
    val colorKey: Int = 0 // 0=cyan/coral, 1=gold, 2=indigo, 3=violet
)

data class Enemy(
    val id: Int,
    val type: EnemyType,
    val ticker: String,
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val hp: Int,
    val maxHp: Int,
    val radius: Float,
    val fireTimer: Float,
    val age: Float = 0f,
    val baseX: Float = x,
    val phaseOffset: Float = 0f,
    val hitFlash: Float = 0f,
    val scoreValue: Int = 100
)

data class PowerUp(
    val id: Int,
    val type: PowerUpType,
    val x: Float,
    val y: Float,
    val vy: Float = 0.22f,
    val age: Float = 0f
)

data class Particle(
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val radius: Float,
    val life: Float,
    val maxLife: Float,
    val colorKey: Int // 0=gold, 1=coral, 2=cyan, 3=white, 4=smoke, 5=violet
)

data class Shockwave(
    val x: Float,
    val y: Float,
    val radius: Float,
    val maxRadius: Float,
    val life: Float,
    val maxLife: Float,
    val isGold: Boolean = false
)

data class FloatingCallout(
    val text: String,
    val x: Float,
    val y: Float,
    val life: Float,
    val maxLife: Float,
    val isGold: Boolean = false
)

data class CloudLayer(
    val x: Float,
    val y: Float,
    val width: Float,
    val height: Float,
    val speed: Float,
    val alpha: Float
)

data class OceanIsland(
    val x: Float,
    val y: Float,
    val radius: Float,
    val seed: Int,
    val speed: Float
)

data class LevelDefinition(
    val number: Int,
    val codename: String,
    val fleetPreview: String,
    val targetKills: Int,
    val hasMiniBoss: Boolean,
    val hasFinalBoss: Boolean,
    val spawnInterval: Float
)

val CAMPAIGN_LEVELS = listOf(
    LevelDefinition(1, "Neon Horizon", "DOGE • SHIB • PEPE", targetKills = 14, hasMiniBoss = false, hasFinalBoss = false, spawnInterval = 0.90f),
    LevelDefinition(2, "Altcoin Grid", "LTC • XRP • ADA • TRX", targetKills = 18, hasMiniBoss = false, hasFinalBoss = false, spawnInterval = 0.78f),
    LevelDefinition(3, "DeFi Rift", "SOL • AVAX + ETH-NODE", targetKills = 16, hasMiniBoss = true, hasFinalBoss = false, spawnInterval = 0.72f),
    LevelDefinition(4, "Layer-2 Orbit", "DOT • NEAR • SOL • XRP", targetKills = 24, hasMiniBoss = false, hasFinalBoss = false, spawnInterval = 0.62f),
    LevelDefinition(5, "Satoshi Citadel", "ELITE + BTC-TITAN BOSS", targetKills = 10, hasMiniBoss = false, hasFinalBoss = true, spawnInterval = 0.76f)
)

data class GameSnapshot(
    val phase: GamePhase = GamePhase.PLAYING,
    val score: Int = 0,
    val level: Int = 1,
    val levelCodename: String = CAMPAIGN_LEVELS.first().codename,
    val levelKills: Int = 0,
    val levelTargetKills: Int = CAMPAIGN_LEVELS.first().targetKills,
    val totalEnemiesDestroyed: Int = 0,
    val xemMedalsCollected: Int = 0,
    val combo: Int = 1,
    val comboTimer: Float = 0f,
    val player: PlayerState = PlayerState(),
    val bullets: List<Bullet> = emptyList(),
    val enemies: List<Enemy> = emptyList(),
    val powerUps: List<PowerUp> = emptyList(),
    val particles: List<Particle> = emptyList(),
    val shockwaves: List<Shockwave> = emptyList(),
    val callouts: List<FloatingCallout> = emptyList(),
    val clouds: List<CloudLayer> = emptyList(),
    val islands: List<OceanIsland> = emptyList(),
    val oceanOffset: Float = 0f,
    val screenShake: Float = 0f,
    val bannerText: String? = null,
    val bannerSubtext: String? = null,
    val bannerTimer: Float = 0f,
    val bannerIsGold: Boolean = false,
    val bossTicker: String? = null,
    val bossHpRatio: Float? = null,
    val propPhase: Float = 0f,
    val elapsedTime: Float = 0f
)
