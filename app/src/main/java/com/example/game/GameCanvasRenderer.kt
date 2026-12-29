package com.example.game

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

object GameCanvasRenderer {
    private val OceanTop = Color(0xFF06162A)
    private val OceanMid = Color(0xFF0A2A4A)
    private val OceanStorm = Color(0xFF0F1938)
    private val WaveLine = Color(0x1E5CC8FF)
    private val IslandSand = Color(0xFF284852)
    private val IslandGreen = Color(0xFF193C38)
    private val IslandFoam = Color(0x3893C5FD)

    private val CyanBright = Color(0xFF38BDF8)
    private val CyanDeep = Color(0xFF0284C7)
    private val GoldBright = Color(0xFFFBBF24)
    private val GoldDeep = Color(0xFFD97706)
    private val CoralBright = Color(0xFFF43F5E)
    private val CoralDark = Color(0xFF881337)
    private val Emerald = Color(0xFF10B981)
    private val VioletBright = Color(0xFFA855F7)
    private val IndigoBright = Color(0xFF818CF8)
    private val IndigoDeep = Color(0xFF312E81)
    private val HullSilver = Color(0xFFE2ECF5)
    private val HullSlate = Color(0xFF64748B)
    private val SmokeGray = Color(0xFF94A3B8)

    fun drawWorld(scope: DrawScope, snap: GameSnapshot) = with(scope) {
        val w = size.width
        val h = size.height

        val shakeX = if (snap.screenShake > 0f) (Random.nextFloat() - 0.5f) * snap.screenShake * w * 2f else 0f
        val shakeY = if (snap.screenShake > 0f) (Random.nextFloat() - 0.5f) * snap.screenShake * h * 2f else 0f

        translate(left = shakeX, top = shakeY) {
            drawOceanBackground(w, h, snap)
            drawIslands(w, h, snap.islands)
            drawClouds(w, h, snap.clouds, alphaScale = 0.65f)
            drawShockwaves(w, h, snap.shockwaves)
            drawPowerUps(w, h, snap.powerUps)
            drawEnemies(w, h, snap.enemies, snap.propPhase)
            drawPlayer(w, h, snap.player, snap.propPhase)
            drawBullets(w, h, snap.bullets)
            drawParticles(w, h, snap.particles)
            drawClouds(w, h, snap.clouds, alphaScale = 0.35f)
        }
    }

    /** Small vector silhouette preview used inside Hangar & Armada cards */
    fun drawHeroPreview(scope: DrawScope, planeId: String) = with(scope) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val unit = minOf(size.width, size.height) * 0.34f
        drawXemAircraft(cx, cy, unit, planeId, propPhase = 0.5f, hasShield = planeId == "xem_03", bankScaleX = 1f, loopScale = 1f)
    }

    /** Small vector silhouette preview for Enemy Codex cards */
    fun drawEnemyPreview(scope: DrawScope, type: EnemyType) = with(scope) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = minOf(size.width, size.height) * 0.28f
        val dummy = Enemy(
            id = 0, type = type, ticker = "", x = 0f, y = 0f, vx = 0f, vy = 0f,
            hp = 100, maxHp = 100, radius = 0.1f, fireTimer = 1f
        )
        drawSingleEnemy(cx, cy, r, dummy, propPhase = 0.4f)
    }

    private fun DrawScope.drawOceanBackground(w: Float, h: Float, snap: GameSnapshot) {
        val bottomColor = when (snap.level) {
            3 -> OceanStorm
            4 -> Color(0xFF0A1628)
            5 -> Color(0xFF1A1412)
            else -> OceanMid
        }
        drawRect(
            brush = Brush.verticalGradient(listOf(OceanTop, bottomColor, OceanTop)),
            size = Size(w, h)
        )
        val rows = 16
        val rowHeight = h / rows
        for (i in -1..rows + 1) {
            val y = ((i + snap.oceanOffset * 2f) % (rows + 2)) * rowHeight - rowHeight
            val drift = sin(snap.elapsedTime * 0.9f + i * 0.7f) * w * 0.03f
            for (j in 0..3) {
                val x = (j * w / 3.2f) + drift + (if (i % 2 == 0) w * 0.1f else 0f)
                drawLine(WaveLine, Offset(x, y), Offset(x + w * 0.12f, y), strokeWidth = 2.5f)
            }
        }
    }

    private fun DrawScope.drawIslands(w: Float, h: Float, islands: List<OceanIsland>) {
        for (isl in islands) {
            val cx = isl.x * w
            val cy = isl.y * h
            val r = isl.radius * w
            drawCircle(color = IslandFoam, radius = r * 1.18f, center = Offset(cx, cy))
            drawCircle(color = IslandSand, radius = r, center = Offset(cx, cy))
            drawCircle(color = IslandGreen, radius = r * 0.72f, center = Offset(cx + r * 0.06f, cy - r * 0.04f))
            drawCircle(color = IslandGreen.copy(alpha = 0.7f), radius = r * 0.42f, center = Offset(cx - r * 0.25f, cy + r * 0.22f))
        }
    }

    private fun DrawScope.drawClouds(w: Float, h: Float, clouds: List<CloudLayer>, alphaScale: Float) {
        for (c in clouds) {
            val cx = c.x * w
            val cy = c.y * h
            val cw = c.width * w
            val ch = c.height * h
            val col = Color.White.copy(alpha = c.alpha * alphaScale)
            drawRoundRect(
                color = col,
                topLeft = Offset(cx - cw / 2f, cy - ch / 2f),
                size = Size(cw, ch),
                cornerRadius = CornerRadius(ch / 2f, ch / 2f)
            )
            drawCircle(color = col, radius = ch * 0.52f, center = Offset(cx - cw * 0.18f, cy - ch * 0.16f))
        }
    }

    private fun DrawScope.drawPlayer(w: Float, h: Float, p: PlayerState, propPhase: Float) {
        if (p.invulnTimer > 0f && p.loopTimer <= 0f && ((p.invulnTimer * 14f).toInt() % 2 == 0)) return
        val cx = p.x * w
        val cy = p.y * h
        val unit = w * 0.068f
        val loopScale = if (p.loopTimer > 0f) 1f + sin((p.loopTimer / 0.75f) * Math.PI).toFloat() * 0.45f else 1f
        val bankScaleX = (1f - abs(p.bank) * 0.20f) * loopScale
        drawXemAircraft(cx, cy, unit, p.planeId, propPhase, p.hasShield, bankScaleX, loopScale)
    }

    private fun DrawScope.drawXemAircraft(
        cx: Float,
        cy: Float,
        unit: Float,
        planeId: String,
        propPhase: Float,
        hasShield: Boolean,
        bankScaleX: Float,
        loopScale: Float
    ) {
        val (wingColor, bodyColor, stripeColor, burnerColor) = when (planeId) {
            "xem_02" -> listOf(GoldBright, Color(0xFFFFFBEB), CyanBright, GoldBright)
            "xem_03" -> listOf(Color(0xFF1E293B), HullSilver, GoldBright, Emerald)
            else -> listOf(HullSilver, Color.White, GoldBright, CyanBright)
        }
        val outlineColor = if (planeId == "xem_03") CyanBright else CyanDeep

        translate(left = cx, top = cy) {
            scale(scaleX = bankScaleX, scaleY = loopScale, pivot = Offset.Zero) {
                drawRoundRect(
                    color = Color.Black.copy(alpha = 0.28f),
                    topLeft = Offset(-unit * 1.1f + 12f, -unit * 0.15f + 22f),
                    size = Size(unit * 2.2f, unit * 0.48f),
                    cornerRadius = CornerRadius(unit * 0.2f, unit * 0.2f)
                )

                val flame = unit * (0.34f + abs(sin(propPhase)) * 0.22f)
                drawOval(burnerColor.copy(alpha = 0.8f), Offset(-unit * 0.54f, unit * 0.62f), Size(unit * 0.16f, flame))
                drawOval(burnerColor.copy(alpha = 0.8f), Offset(unit * 0.38f, unit * 0.62f), Size(unit * 0.16f, flame))

                val wing = Path().apply {
                    moveTo(-unit * 1.24f, unit * 0.08f)
                    lineTo(-unit * 0.18f, -unit * 0.26f)
                    lineTo(unit * 0.18f, -unit * 0.26f)
                    lineTo(unit * 1.24f, unit * 0.08f)
                    lineTo(unit * 1.06f, unit * 0.27f)
                    lineTo(-unit * 1.06f, unit * 0.27f)
                    close()
                }
                drawPath(wing, color = wingColor)
                drawPath(wing, color = outlineColor, style = Stroke(width = 2.2f))

                // Signature XEM triple-petal wing stripes
                drawRect(stripeColor, Offset(-unit * 0.94f, -unit * 0.02f), Size(unit * 0.18f, unit * 0.22f))
                drawRect(stripeColor, Offset(unit * 0.76f, -unit * 0.02f), Size(unit * 0.18f, unit * 0.22f))

                // Twin stabilizer & booms
                drawRoundRect(HullSlate, Offset(-unit * 0.56f, unit * 0.68f), Size(unit * 1.12f, unit * 0.16f), CornerRadius(6f, 6f))
                drawRoundRect(wingColor, Offset(-unit * 0.54f, -unit * 0.52f), Size(unit * 0.19f, unit * 1.32f), CornerRadius(unit * 0.09f, unit * 0.09f))
                drawRoundRect(wingColor, Offset(unit * 0.35f, -unit * 0.52f), Size(unit * 0.19f, unit * 1.32f), CornerRadius(unit * 0.09f, unit * 0.09f))

                val propW = unit * (0.28f + 0.12f * sin(propPhase))
                drawLine(Color.White.copy(alpha = 0.85f), Offset(-unit * 0.445f - propW / 2f, -unit * 0.56f), Offset(-unit * 0.445f + propW / 2f, -unit * 0.56f), 4f)
                drawLine(Color.White.copy(alpha = 0.85f), Offset(unit * 0.445f - propW / 2f, -unit * 0.56f), Offset(unit * 0.445f + propW / 2f, -unit * 0.56f), 4f)

                val body = Path().apply {
                    moveTo(0f, -unit * 0.98f)
                    lineTo(unit * 0.22f, -unit * 0.28f)
                    lineTo(unit * 0.19f, unit * 0.36f)
                    lineTo(0f, unit * 0.52f)
                    lineTo(-unit * 0.19f, unit * 0.36f)
                    lineTo(-unit * 0.22f, -unit * 0.28f)
                    close()
                }
                drawPath(body, color = bodyColor)
                drawOval(color = CyanBright, topLeft = Offset(-unit * 0.09f, -unit * 0.32f), size = Size(unit * 0.18f, unit * 0.38f))
                drawOval(color = GoldBright, topLeft = Offset(-unit * 0.07f, -unit * 0.74f), size = Size(unit * 0.14f, unit * 0.14f))

                if (hasShield) {
                    drawCircle(color = CyanBright.copy(alpha = 0.20f), radius = unit * 1.48f, center = Offset.Zero)
                    drawCircle(color = CyanBright.copy(alpha = 0.82f), radius = unit * 1.48f, center = Offset.Zero, style = Stroke(width = 3.5f))
                }
            }
        }
    }

    private fun DrawScope.drawEnemies(w: Float, h: Float, enemies: List<Enemy>, propPhase: Float) {
        for (e in enemies) {
            drawSingleEnemy(e.x * w, e.y * h, e.radius * w, e, propPhase)
        }
    }

    private fun DrawScope.drawSingleEnemy(cx: Float, cy: Float, r: Float, e: Enemy, propPhase: Float) {
        val isFlashing = e.hitFlash > 0f
        translate(left = cx, top = cy) {
            when (e.type) {
                EnemyType.SCOUT -> {
                    val hull = when {
                        isFlashing -> Color.White
                        e.ticker == "PEPE" -> Emerald
                        e.ticker == "DOGE" -> GoldBright
                        e.ticker == "BONK" -> Color(0xFFFB923C)
                        else -> CoralBright
                    }
                    val path = Path().apply {
                        moveTo(0f, r * 1.05f)
                        lineTo(r * 0.25f, r * 0.22f)
                        lineTo(r * 1.15f, -r * 0.20f)
                        lineTo(r * 1.05f, -r * 0.45f)
                        lineTo(r * 0.20f, -r * 0.32f)
                        lineTo(r * 0.48f, -r * 0.92f)
                        lineTo(-r * 0.48f, -r * 0.92f)
                        lineTo(-r * 0.20f, -r * 0.32f)
                        lineTo(-r * 1.05f, -r * 0.45f)
                        lineTo(-r * 1.15f, -r * 0.20f)
                        lineTo(-r * 0.25f, r * 0.22f)
                        close()
                    }
                    drawPath(path, hull)
                    drawCircle(color = Color(0xFF0F172A), radius = r * 0.22f, center = Offset(0f, r * 0.05f))
                }

                EnemyType.BOMBER -> {
                    val accent = when (e.ticker) {
                        "XRP" -> CyanBright
                        "ADA" -> Color(0xFF60A5FA)
                        "TRX" -> CoralBright
                        else -> HullSilver
                    }
                    drawRoundRect(
                        color = if (isFlashing) Color.White else Color(0xFF475569),
                        topLeft = Offset(-r * 1.25f, -r * 0.28f),
                        size = Size(r * 2.5f, r * 0.56f),
                        cornerRadius = CornerRadius(r * 0.16f, r * 0.16f)
                    )
                    drawRoundRect(
                        color = if (isFlashing) Color.White else Color(0xFF334155),
                        topLeft = Offset(-r * 0.32f, -r * 0.96f),
                        size = Size(r * 0.64f, r * 1.92f),
                        cornerRadius = CornerRadius(r * 0.28f, r * 0.28f)
                    )
                    drawCircle(color = accent, radius = r * 0.24f, center = Offset(-r * 0.68f, r * 0.25f))
                    drawCircle(color = accent, radius = r * 0.24f, center = Offset(r * 0.68f, r * 0.25f))
                    drawCircle(color = GoldBright, radius = r * 0.20f, center = Offset(0f, r * 0.28f))
                }

                EnemyType.GUNSHIP -> {
                    val accent = when (e.ticker) {
                        "AVAX" -> CoralBright
                        "DOT" -> Color(0xFFEC4899)
                        "NEAR" -> Emerald
                        else -> VioletBright
                    }
                    val wing = Path().apply {
                        moveTo(0f, r * 1.15f)
                        lineTo(r * 1.35f, -r * 0.25f)
                        lineTo(r * 0.85f, -r * 0.85f)
                        lineTo(0f, -r * 0.45f)
                        lineTo(-r * 0.85f, -r * 0.85f)
                        lineTo(-r * 1.35f, -r * 0.25f)
                        close()
                    }
                    drawPath(wing, if (isFlashing) Color.White else Color(0xFF1E293B))
                    drawPath(wing, accent, style = Stroke(width = 3.2f))
                    drawCircle(color = accent, radius = r * 0.28f, center = Offset.Zero)
                }

                EnemyType.MINI_BOSS -> {
                    // Iconic ETH-NODE rotating diamond fortress
                    val diamond = Path().apply {
                        moveTo(0f, -r * 1.18f)
                        lineTo(r * 0.96f, 0f)
                        lineTo(0f, r * 1.18f)
                        lineTo(-r * 0.96f, 0f)
                        close()
                    }
                    drawPath(diamond, if (isFlashing) Color.White else IndigoDeep)
                    drawPath(diamond, IndigoBright, style = Stroke(width = 5f))
                    val inner = Path().apply {
                        moveTo(0f, -r * 0.66f)
                        lineTo(r * 0.54f, 0f)
                        lineTo(0f, r * 0.66f)
                        lineTo(-r * 0.54f, 0f)
                        close()
                    }
                    drawPath(inner, IndigoBright.copy(alpha = 0.85f))
                    drawLine(Color.White, Offset(-r * 0.96f, 0f), Offset(r * 0.96f, 0f), strokeWidth = 3f)
                    val pulse = 0.26f + 0.08f * sin(propPhase * 0.5f)
                    drawCircle(CyanBright.copy(alpha = 0.5f), radius = r * (pulse + 0.14f), center = Offset.Zero)
                    drawCircle(Color.White, radius = r * pulse * 0.8f, center = Offset.Zero)
                }

                EnemyType.BOSS -> {
                    // Massive BTC-TITAN armored golden flying wing
                    val hull = if (isFlashing) Color(0xFFF1F5F9) else Color(0xFF1F160A)
                    val accent = if (e.hp < e.maxHp / 2) CoralBright else GoldBright

                    val wing = Path().apply {
                        moveTo(-r * 1.65f, -r * 0.15f)
                        lineTo(-r * 0.95f, -r * 0.85f)
                        lineTo(r * 0.95f, -r * 0.85f)
                        lineTo(r * 1.65f, -r * 0.15f)
                        lineTo(r * 1.38f, r * 0.55f)
                        lineTo(r * 0.42f, r * 0.82f)
                        lineTo(0f, r * 1.05f)
                        lineTo(-r * 0.42f, r * 0.82f)
                        lineTo(-r * 1.38f, r * 0.55f)
                        close()
                    }
                    drawPath(wing, hull)
                    drawPath(wing, accent, style = Stroke(width = 5.5f))

                    drawRect(Color(0xFF3E2D13), Offset(-r * 1.25f, -r * 0.12f), Size(r * 0.5f, r * 0.42f))
                    drawRect(Color(0xFF3E2D13), Offset(r * 0.75f, -r * 0.12f), Size(r * 0.5f, r * 0.42f))
                    drawCircle(color = accent, radius = r * 0.16f, center = Offset(-r * 1.0f, r * 0.18f))
                    drawCircle(color = accent, radius = r * 0.16f, center = Offset(r * 1.0f, r * 0.18f))

                    val pulse = 0.30f + 0.06f * sin(propPhase * 0.4f)
                    drawCircle(color = GoldDeep.copy(alpha = 0.5f), radius = r * (pulse + 0.16f), center = Offset(0f, r * 0.12f))
                    drawCircle(color = accent, radius = r * pulse, center = Offset(0f, r * 0.12f))
                }
            }
        }
    }

    private fun DrawScope.drawBullets(w: Float, h: Float, bullets: List<Bullet>) {
        for (b in bullets) {
            val cx = b.x * w
            val cy = b.y * h
            val r = b.radius * w
            if (b.fromPlayer) {
                val color = if (b.isHeavy || b.colorKey == 1) GoldBright else CyanBright
                drawRoundRect(
                    color = color,
                    topLeft = Offset(cx - r * 0.6f, cy - r * 1.8f),
                    size = Size(r * 1.2f, r * 3.6f),
                    cornerRadius = CornerRadius(r, r)
                )
                drawCircle(color = Color.White, radius = r * 0.45f, center = Offset(cx, cy - r * 0.6f))
            } else {
                val outer = when (b.colorKey) {
                    1 -> GoldBright
                    2 -> IndigoBright
                    3 -> VioletBright
                    else -> CoralBright
                }
                drawCircle(color = outer, radius = r * 1.15f, center = Offset(cx, cy))
                drawCircle(color = Color.White, radius = r * 0.52f, center = Offset(cx, cy))
            }
        }
    }

    private fun DrawScope.drawPowerUps(w: Float, h: Float, powerUps: List<PowerUp>) {
        for (pu in powerUps) {
            val cx = pu.x * w
            val cy = pu.y * h
            val r = w * 0.042f
            val glowColor = when (pu.type) {
                PowerUpType.WEAPON -> GoldBright
                PowerUpType.SHIELD -> CyanBright
                PowerUpType.BOMB -> Emerald
                PowerUpType.XEM_MEDAL -> GoldDeep
            }
            val spin = pu.age * 110f
            translate(left = cx, top = cy) {
                drawCircle(color = glowColor.copy(alpha = 0.25f), radius = r * 1.38f)
                rotate(degrees = if (pu.type == PowerUpType.XEM_MEDAL) spin else 0f) {
                    val hex = Path().apply {
                        for (i in 0 until 6) {
                            val ang = Math.toRadians((i * 60 - 30).toDouble())
                            val px = cos(ang).toFloat() * r
                            val py = sin(ang).toFloat() * r
                            if (i == 0) moveTo(px, py) else lineTo(px, py)
                        }
                        close()
                    }
                    drawPath(hex, color = glowColor)
                    drawPath(hex, color = Color.White, style = Stroke(width = 2.5f))
                }
                when (pu.type) {
                    PowerUpType.WEAPON -> {
                        drawLine(Color(0xFF071426), Offset(0f, -r * 0.52f), Offset(0f, r * 0.48f), 4f)
                        drawLine(Color(0xFF071426), Offset(-r * 0.36f, -r * 0.1f), Offset(0f, -r * 0.52f), 4f)
                        drawLine(Color(0xFF071426), Offset(r * 0.36f, -r * 0.1f), Offset(0f, -r * 0.52f), 4f)
                    }
                    PowerUpType.SHIELD -> {
                        drawCircle(Color(0xFF071426), radius = r * 0.38f, style = Stroke(width = 3.5f))
                    }
                    PowerUpType.BOMB -> {
                        drawCircle(Color(0xFF071426), radius = r * 0.28f)
                        drawCircle(Color.White, radius = r * 0.12f, center = Offset(-r * 0.08f, -r * 0.08f))
                    }
                    PowerUpType.XEM_MEDAL -> {
                        drawCircle(Color.White, radius = r * 0.28f, style = Stroke(width = 3f))
                    }
                }
            }
        }
    }

    private fun DrawScope.drawParticles(w: Float, h: Float, particles: List<Particle>) {
        for (pt in particles) {
            val alpha = (pt.life / pt.maxLife).coerceIn(0f, 1f)
            val color = when (pt.colorKey) {
                0 -> GoldBright
                1 -> CoralBright
                2 -> CyanBright
                3 -> Color.White
                5 -> IndigoBright
                else -> SmokeGray
            }.copy(alpha = alpha)
            drawCircle(
                color = color,
                radius = pt.radius * w * (0.4f + alpha * 0.8f),
                center = Offset(pt.x * w, pt.y * h)
            )
        }
    }

    private fun DrawScope.drawShockwaves(w: Float, h: Float, shockwaves: List<Shockwave>) {
        for (sw in shockwaves) {
            val alpha = (sw.life / sw.maxLife).coerceIn(0f, 1f)
            val color = (if (sw.isGold) GoldBright else CyanBright).copy(alpha = alpha * 0.85f)
            drawCircle(
                color = color,
                radius = sw.radius * w,
                center = Offset(sw.x * w, sw.y * h),
                style = Stroke(width = 4f + alpha * 6f)
            )
        }
    }
}
