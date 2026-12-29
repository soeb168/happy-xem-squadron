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

/**
 * Modern cyber-orbital arcade renderer: obsidian stratosphere grid, glowing radar rings,
 * sleek swept-wing stealth XEM interceptors, holographic crypto fleet silhouettes, and plasma VFX.
 */
object GameCanvasRenderer {
    private val SpaceTop = Color(0xFF040712)
    private val SpaceMid = Color(0xFF0A142B)
    private val RiftMid = Color(0xFF130F33)
    private val CitadelMid = Color(0xFF1B120B)

    private val GridLine = Color(0x2022D3EE)
    private val GridLineGold = Color(0x1EFBBF24)
    private val RadarRing = Color(0x1A38BDF8)

    private val CyanBright = Color(0xFF22D3EE)
    private val CyanGlow = Color(0x4422D3EE)
    private val GoldBright = Color(0xFFFBBF24)
    private val GoldDeep = Color(0xFFD97706)
    private val GoldGlow = Color(0x44FBBF24)
    private val CoralBright = Color(0xFFFB7185)
    private val CoralGlow = Color(0x44FB7185)
    private val Emerald = Color(0xFF34D399)
    private val VioletBright = Color(0xFFC084FC)
    private val IndigoBright = Color(0xFF818CF8)
    private val IndigoDeep = Color(0xFF1E1B4B)
    private val StealthSlate = Color(0xFF1E293B)
    private val StealthSilver = Color(0xFFE2E8F0)
    private val SmokeGray = Color(0xFF64748B)

    fun drawWorld(scope: DrawScope, snap: GameSnapshot) = with(scope) {
        val w = size.width
        val h = size.height

        val shakeX = if (snap.screenShake > 0f) (Random.nextFloat() - 0.5f) * snap.screenShake * w * 2f else 0f
        val shakeY = if (snap.screenShake > 0f) (Random.nextFloat() - 0.5f) * snap.screenShake * h * 2f else 0f

        translate(left = shakeX, top = shakeY) {
            drawStratosphereBackground(w, h, snap)
            drawOrbitalNodes(w, h, snap.islands, snap.elapsedTime)
            drawSpeedStreaks(w, h, snap.clouds, alphaScale = 0.7f)
            drawShockwaves(w, h, snap.shockwaves)
            drawPowerUps(w, h, snap.powerUps)
            drawEnemies(w, h, snap.enemies, snap.propPhase)
            drawPlayer(w, h, snap.player, snap.propPhase)
            drawBullets(w, h, snap.bullets)
            drawParticles(w, h, snap.particles)
            drawSpeedStreaks(w, h, snap.clouds, alphaScale = 0.35f)

            // Low-hull subtle red danger edge glow
            if (snap.player.lives == 1 && snap.phase == GamePhase.PLAYING) {
                val pulse = 0.14f + 0.08f * sin(snap.elapsedTime * 7f)
                drawRect(
                    brush = Brush.radialGradient(
                        0.55f to Color.Transparent,
                        1f to CoralBright.copy(alpha = pulse),
                        center = Offset(w / 2f, h / 2f),
                        radius = maxOf(w, h) * 0.72f
                    ),
                    size = Size(w, h)
                )
            }
        }
    }

    /** Crisp vector silhouette preview for Hangar & Armada spotlight cards */
    fun drawHeroPreview(scope: DrawScope, planeId: String) = with(scope) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val unit = minOf(size.width, size.height) * 0.34f
        drawCircle(
            brush = Brush.radialGradient(
                listOf(
                    when (planeId) {
                        "xem_02" -> GoldGlow
                        "xem_03" -> Color(0x4434D399)
                        else -> CyanGlow
                    },
                    Color.Transparent
                ),
                center = Offset(cx, cy),
                radius = minOf(size.width, size.height) * 0.48f
            ),
            radius = minOf(size.width, size.height) * 0.48f,
            center = Offset(cx, cy)
        )
        drawStealthXemJet(cx, cy, unit, planeId, propPhase = 0.6f, hasShield = planeId == "xem_03", bankScaleX = 1f, loopScale = 1f)
    }

    /** Crisp vector silhouette preview for Rival Crypto Fleet cards */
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

    private fun DrawScope.drawStratosphereBackground(w: Float, h: Float, snap: GameSnapshot) {
        val midColor = when (snap.level) {
            3 -> RiftMid
            5 -> CitadelMid
            else -> SpaceMid
        }
        val gridCol = if (snap.level == 5) GridLineGold else GridLine

        drawRect(
            brush = Brush.verticalGradient(listOf(SpaceTop, midColor, SpaceTop)),
            size = Size(w, h)
        )

        // Subtle luminous vertical data-grid columns
        val cols = 6
        val colW = w / cols
        for (i in 1 until cols) {
            val x = i * colW
            drawLine(
                brush = Brush.verticalGradient(listOf(Color.Transparent, gridCol, Color.Transparent)),
                start = Offset(x, 0f),
                end = Offset(x, h),
                strokeWidth = 1.6f
            )
        }

        // Scrolling horizontal orbital grid beams
        val rows = 14
        val rowH = h / rows
        for (i in -1..rows + 1) {
            val y = ((i + snap.oceanOffset * 2.2f) % (rows + 2)) * rowH - rowH
            drawLine(gridCol, Offset(0f, y), Offset(w, y), strokeWidth = 1.5f)
        }

        // Drifting subtle starlight dust dots
        for (s in 0 until 24) {
            val sx = ((s * 97 + 13) % 100) / 100f * w
            val sy = (((s * 53) / 100f + snap.oceanOffset * (0.4f + (s % 3) * 0.25f)) % 1f) * h
            val r = 1.2f + (s % 3) * 0.8f
            val alpha = 0.22f + 0.18f * sin(snap.elapsedTime * 2f + s)
            drawCircle(
                color = (if (s % 5 == 0) CyanBright else Color.White).copy(alpha = alpha),
                radius = r,
                center = Offset(sx, sy)
            )
        }
    }

    private fun DrawScope.drawOrbitalNodes(w: Float, h: Float, nodes: List<OceanIsland>, time: Float) {
        for (n in nodes) {
            val cx = n.x * w
            val cy = n.y * h
            val r = n.radius * w * 1.15f
            drawCircle(color = RadarRing, radius = r, center = Offset(cx, cy), style = Stroke(width = 1.8f))
            drawCircle(color = RadarRing.copy(alpha = 0.08f), radius = r * 0.62f, center = Offset(cx, cy))
            val sweepAngle = (time * 32f + n.seed) % 360f
            rotate(degrees = sweepAngle, pivot = Offset(cx, cy)) {
                drawLine(
                    color = CyanBright.copy(alpha = 0.16f),
                    start = Offset(cx, cy),
                    end = Offset(cx + r, cy),
                    strokeWidth = 2f
                )
            }
            drawCircle(color = CyanBright.copy(alpha = 0.22f), radius = 4f, center = Offset(cx, cy))
        }
    }

    private fun DrawScope.drawSpeedStreaks(w: Float, h: Float, clouds: List<CloudLayer>, alphaScale: Float) {
        for (c in clouds) {
            val cx = c.x * w
            val cy = c.y * h
            val len = c.height * h * 1.45f
            val col = CyanBright.copy(alpha = c.alpha * alphaScale * 0.55f)
            drawLine(
                brush = Brush.verticalGradient(listOf(Color.Transparent, col, Color.Transparent)),
                start = Offset(cx, cy - len / 2f),
                end = Offset(cx, cy + len / 2f),
                strokeWidth = 2.2f
            )
        }
    }

    private fun DrawScope.drawPlayer(w: Float, h: Float, p: PlayerState, propPhase: Float) {
        if (p.invulnTimer > 0f && p.loopTimer <= 0f && ((p.invulnTimer * 14f).toInt() % 2 == 0)) return
        val cx = p.x * w
        val cy = p.y * h
        val unit = w * 0.072f
        val loopScale = if (p.loopTimer > 0f) 1f + sin((p.loopTimer / 0.75f) * Math.PI).toFloat() * 0.48f else 1f
        val bankScaleX = (1f - abs(p.bank) * 0.22f) * loopScale
        drawStealthXemJet(cx, cy, unit, p.planeId, propPhase, p.hasShield, bankScaleX, loopScale)
    }

    private fun DrawScope.drawStealthXemJet(
        cx: Float,
        cy: Float,
        unit: Float,
        planeId: String,
        propPhase: Float,
        hasShield: Boolean,
        bankScaleX: Float,
        loopScale: Float
    ) {
        val hullDark: Color
        val hullLight: Color
        val neonTrim: Color
        val burnerCore: Color
        val burnerGlow: Color

        when (planeId) {
            "xem_02" -> {
                hullDark = Color(0xFF451A03)
                hullLight = GoldBright
                neonTrim = CyanBright
                burnerCore = Color(0xFFFEF08A)
                burnerGlow = GoldBright
            }
            "xem_03" -> {
                hullDark = Color(0xFF0F172A)
                hullLight = Color(0xFF334155)
                neonTrim = Emerald
                burnerCore = Color(0xFFA7F3D0)
                burnerGlow = Emerald
            }
            else -> {
                hullDark = StealthSlate
                hullLight = StealthSilver
                neonTrim = CyanBright
                burnerCore = Color(0xFFFEF08A)
                burnerGlow = GoldBright
            }
        }

        translate(left = cx, top = cy) {
            scale(scaleX = bankScaleX, scaleY = loopScale, pivot = Offset.Zero) {
                // Soft ambient thruster halo
                drawCircle(
                    brush = Brush.radialGradient(listOf(burnerGlow.copy(alpha = 0.42f), Color.Transparent)),
                    radius = unit * 1.15f,
                    center = Offset(0f, unit * 0.62f)
                )

                // Twin plasma afterburner cones
                val flame = unit * (0.48f + abs(sin(propPhase)) * 0.28f)
                drawOval(burnerGlow.copy(alpha = 0.78f), Offset(-unit * 0.44f, unit * 0.56f), Size(unit * 0.24f, flame))
                drawOval(burnerCore, Offset(-unit * 0.38f, unit * 0.56f), Size(unit * 0.12f, flame * 0.65f))
                drawOval(burnerGlow.copy(alpha = 0.78f), Offset(unit * 0.20f, unit * 0.56f), Size(unit * 0.24f, flame))
                drawOval(burnerCore, Offset(unit * 0.26f, unit * 0.56f), Size(unit * 0.12f, flame * 0.65f))

                // Swept stealth main wing (faceted modern jet silhouette)
                val wing = Path().apply {
                    moveTo(0f, -unit * 0.58f)
                    lineTo(unit * 1.28f, unit * 0.36f)
                    lineTo(unit * 1.05f, unit * 0.58f)
                    lineTo(unit * 0.48f, unit * 0.46f)
                    lineTo(unit * 0.56f, unit * 0.78f)
                    lineTo(unit * 0.18f, unit * 0.66f)
                    lineTo(0f, unit * 0.52f)
                    lineTo(-unit * 0.18f, unit * 0.66f)
                    lineTo(-unit * 0.56f, unit * 0.78f)
                    lineTo(-unit * 0.48f, unit * 0.46f)
                    lineTo(-unit * 1.05f, unit * 0.58f)
                    lineTo(-unit * 1.28f, unit * 0.36f)
                    close()
                }
                drawPath(wing, color = hullDark)
                drawPath(wing, color = neonTrim, style = Stroke(width = 2.6f))

                // Luminous gold XEM wing chevrons
                val leftChevron = Path().apply {
                    moveTo(-unit * 0.54f, unit * 0.08f)
                    lineTo(-unit * 0.96f, unit * 0.38f)
                    lineTo(-unit * 0.76f, unit * 0.44f)
                    lineTo(-unit * 0.44f, unit * 0.20f)
                    close()
                }
                val rightChevron = Path().apply {
                    moveTo(unit * 0.54f, unit * 0.08f)
                    lineTo(unit * 0.96f, unit * 0.38f)
                    lineTo(unit * 0.76f, unit * 0.44f)
                    lineTo(unit * 0.44f, unit * 0.20f)
                    close()
                }
                drawPath(leftChevron, GoldBright)
                drawPath(rightChevron, GoldBright)

                // Forward canards
                val canards = Path().apply {
                    moveTo(0f, -unit * 0.78f)
                    lineTo(unit * 0.52f, -unit * 0.24f)
                    lineTo(unit * 0.18f, -unit * 0.18f)
                    lineTo(-unit * 0.18f, -unit * 0.18f)
                    lineTo(-unit * 0.52f, -unit * 0.24f)
                    close()
                }
                drawPath(canards, hullLight)

                // Central angular fuselage
                val fuselage = Path().apply {
                    moveTo(0f, -unit * 1.08f)
                    lineTo(unit * 0.24f, -unit * 0.20f)
                    lineTo(unit * 0.32f, unit * 0.58f)
                    lineTo(0f, unit * 0.44f)
                    lineTo(-unit * 0.32f, unit * 0.58f)
                    lineTo(-unit * 0.24f, -unit * 0.20f)
                    close()
                }
                drawPath(fuselage, color = hullLight)
                drawPath(fuselage, color = neonTrim.copy(alpha = 0.7f), style = Stroke(width = 1.6f))

                // Glowing stealth glass canopy
                drawOval(
                    brush = Brush.verticalGradient(listOf(Color.White, CyanBright, Color(0xFF0E7490))),
                    topLeft = Offset(-unit * 0.10f, -unit * 0.48f),
                    size = Size(unit * 0.20f, unit * 0.42f)
                )

                // Subtle wingtip strobe lights
                val strobe = 0.55f + 0.45f * sin(propPhase * 0.8f)
                drawCircle(neonTrim.copy(alpha = strobe), radius = unit * 0.08f, center = Offset(-unit * 1.24f, unit * 0.36f))
                drawCircle(GoldBright.copy(alpha = strobe), radius = unit * 0.08f, center = Offset(unit * 1.24f, unit * 0.36f))

                // Hexagonal energy shield dome
                if (hasShield) {
                    drawCircle(color = CyanBright.copy(alpha = 0.16f), radius = unit * 1.50f, center = Offset.Zero)
                    val hex = Path().apply {
                        for (i in 0 until 6) {
                            val ang = Math.toRadians((i * 60).toDouble() + propPhase * 6.0)
                            val px = cos(ang).toFloat() * unit * 1.48f
                            val py = sin(ang).toFloat() * unit * 1.48f
                            if (i == 0) moveTo(px, py) else lineTo(px, py)
                        }
                        close()
                    }
                    drawPath(hex, CyanBright.copy(alpha = 0.82f), style = Stroke(width = 3.2f))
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
                    val accent = when {
                        isFlashing -> Color.White
                        e.ticker == "PEPE" -> Emerald
                        e.ticker == "DOGE" -> GoldBright
                        e.ticker == "BONK" -> Color(0xFFFB923C)
                        else -> CoralBright
                    }
                    // Angular razor drone silhouette
                    drawCircle(accent.copy(alpha = 0.22f), radius = r * 1.15f)
                    val drone = Path().apply {
                        moveTo(0f, r * 1.12f)
                        lineTo(r * 1.15f, -r * 0.28f)
                        lineTo(r * 0.50f, -r * 0.82f)
                        lineTo(0f, -r * 0.40f)
                        lineTo(-r * 0.50f, -r * 0.82f)
                        lineTo(-r * 1.15f, -r * 0.28f)
                        close()
                    }
                    drawPath(drone, if (isFlashing) Color.White else Color(0xFF141B2D))
                    drawPath(drone, accent, style = Stroke(width = 3f))
                    drawCircle(accent, radius = r * 0.24f, center = Offset(0f, r * 0.14f))
                    drawCircle(Color.White, radius = r * 0.10f, center = Offset(0f, r * 0.14f))
                }

                EnemyType.BOMBER -> {
                    val accent = when (e.ticker) {
                        "XRP" -> CyanBright
                        "ADA" -> Color(0xFF60A5FA)
                        "TRX" -> CoralBright
                        else -> StealthSilver
                    }
                    drawCircle(accent.copy(alpha = 0.18f), radius = r * 1.25f)
                    val hull = Path().apply {
                        moveTo(-r * 1.28f, -r * 0.22f)
                        lineTo(-r * 0.65f, -r * 0.78f)
                        lineTo(r * 0.65f, -r * 0.78f)
                        lineTo(r * 1.28f, -r * 0.22f)
                        lineTo(r * 0.92f, r * 0.52f)
                        lineTo(0f, r * 0.96f)
                        lineTo(-r * 0.92f, r * 0.52f)
                        close()
                    }
                    drawPath(hull, if (isFlashing) Color.White else Color(0xFF182236))
                    drawPath(hull, accent, style = Stroke(width = 3.2f))
                    drawCircle(accent, radius = r * 0.19f, center = Offset(-r * 0.60f, r * 0.20f))
                    drawCircle(accent, radius = r * 0.19f, center = Offset(r * 0.60f, r * 0.20f))
                    drawCircle(GoldBright, radius = r * 0.22f, center = Offset(0f, r * 0.08f))
                }

                EnemyType.GUNSHIP -> {
                    val accent = when (e.ticker) {
                        "AVAX" -> CoralBright
                        "DOT" -> Color(0xFFF472B6)
                        "NEAR" -> Emerald
                        else -> VioletBright
                    }
                    drawCircle(accent.copy(alpha = 0.22f), radius = r * 1.28f)
                    val jet = Path().apply {
                        moveTo(0f, r * 1.22f)
                        lineTo(r * 1.38f, -r * 0.12f)
                        lineTo(r * 0.76f, -r * 0.92f)
                        lineTo(r * 0.22f, -r * 0.42f)
                        lineTo(0f, -r * 0.80f)
                        lineTo(-r * 0.22f, -r * 0.42f)
                        lineTo(-r * 0.76f, -r * 0.92f)
                        lineTo(-r * 1.38f, -r * 0.12f)
                        close()
                    }
                    drawPath(jet, if (isFlashing) Color.White else Color(0xFF17132B))
                    drawPath(jet, accent, style = Stroke(width = 3.5f))
                    drawCircle(accent, radius = r * 0.24f, center = Offset.Zero)
                    drawCircle(Color.White, radius = r * 0.10f, center = Offset.Zero)
                }

                EnemyType.MINI_BOSS -> {
                    // Holographic ETH-NODE rotating octahedron
                    drawCircle(
                        brush = Brush.radialGradient(listOf(IndigoBright.copy(alpha = 0.42f), Color.Transparent)),
                        radius = r * 1.55f
                    )
                    rotate(degrees = propPhase * 8f) {
                        drawCircle(IndigoBright.copy(alpha = 0.45f), radius = r * 1.22f, style = Stroke(width = 2.5f))
                        drawCircle(CyanBright, radius = r * 0.11f, center = Offset(r * 1.22f, 0f))
                        drawCircle(CyanBright, radius = r * 0.11f, center = Offset(-r * 1.22f, 0f))
                    }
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
                        moveTo(0f, -r * 0.64f)
                        lineTo(r * 0.52f, 0f)
                        lineTo(0f, r * 0.64f)
                        lineTo(-r * 0.52f, 0f)
                        close()
                    }
                    drawPath(inner, IndigoBright.copy(alpha = 0.8f))
                    val pulse = 0.26f + 0.08f * sin(propPhase * 0.5f)
                    drawCircle(Color.White, radius = r * pulse * 0.85f, center = Offset.Zero)
                }

                EnemyType.BOSS -> {
                    // Modern BTC-TITAN orbital dreadnought fortress
                    val rage = e.hp < e.maxHp / 2
                    val accent = if (rage) CoralBright else GoldBright
                    val halo = if (rage) CoralGlow else GoldGlow

                    drawCircle(
                        brush = Brush.radialGradient(listOf(halo, Color.Transparent)),
                        radius = r * 1.85f
                    )

                    val wing = Path().apply {
                        moveTo(-r * 1.72f, -r * 0.18f)
                        lineTo(-r * 1.05f, -r * 0.90f)
                        lineTo(r * 1.05f, -r * 0.90f)
                        lineTo(r * 1.72f, -r * 0.18f)
                        lineTo(r * 1.40f, r * 0.58f)
                        lineTo(r * 0.52f, r * 0.84f)
                        lineTo(0f, r * 1.10f)
                        lineTo(-r * 0.52f, r * 0.84f)
                        lineTo(-r * 1.40f, r * 0.58f)
                        close()
                    }
                    drawPath(wing, if (isFlashing) Color(0xFFF8FAFC) else Color(0xFF171310))
                    drawPath(wing, accent, style = Stroke(width = 5.5f))

                    // Laser nacelles
                    drawRoundRect(Color(0xFF332615), Offset(-r * 1.32f, -r * 0.16f), Size(r * 0.54f, r * 0.48f), CornerRadius(8f, 8f))
                    drawRoundRect(Color(0xFF332615), Offset(r * 0.78f, -r * 0.16f), Size(r * 0.54f, r * 0.48f), CornerRadius(8f, 8f))
                    drawCircle(accent, radius = r * 0.16f, center = Offset(-r * 1.05f, r * 0.22f))
                    drawCircle(accent, radius = r * 0.16f, center = Offset(r * 1.05f, r * 0.22f))

                    // Pulsing plasma reactor core
                    val pulse = 0.28f + 0.08f * sin(propPhase * 0.45f)
                    drawCircle(accent.copy(alpha = 0.45f), radius = r * (pulse + 0.20f), center = Offset(0f, r * 0.12f))
                    drawCircle(accent, radius = r * pulse, center = Offset(0f, r * 0.12f))
                    drawCircle(Color.White, radius = r * pulse * 0.52f, center = Offset(0f, r * 0.12f))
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
                drawOval(
                    color = color.copy(alpha = 0.32f),
                    topLeft = Offset(cx - r * 1.25f, cy - r * 2.5f),
                    size = Size(r * 2.5f, r * 5.0f)
                )
                drawRoundRect(
                    color = color,
                    topLeft = Offset(cx - r * 0.52f, cy - r * 2.0f),
                    size = Size(r * 1.04f, r * 4.0f),
                    cornerRadius = CornerRadius(r, r)
                )
                drawCircle(color = Color.White, radius = r * 0.42f, center = Offset(cx, cy - r * 0.7f))
            } else {
                val outer = when (b.colorKey) {
                    1 -> GoldBright
                    2 -> IndigoBright
                    3 -> VioletBright
                    else -> CoralBright
                }
                drawCircle(color = outer.copy(alpha = 0.32f), radius = r * 1.75f, center = Offset(cx, cy))
                drawCircle(color = outer, radius = r * 1.05f, center = Offset(cx, cy))
                drawCircle(color = Color.White, radius = r * 0.48f, center = Offset(cx, cy))
            }
        }
    }

    private fun DrawScope.drawPowerUps(w: Float, h: Float, powerUps: List<PowerUp>) {
        for (pu in powerUps) {
            val cx = pu.x * w
            val cy = pu.y * h
            val r = w * 0.044f
            val glowColor = when (pu.type) {
                PowerUpType.WEAPON -> GoldBright
                PowerUpType.SHIELD -> CyanBright
                PowerUpType.BOMB -> Emerald
                PowerUpType.XEM_MEDAL -> GoldDeep
            }
            val pulse = 1.30f + 0.16f * sin(pu.age * 7f)
            translate(left = cx, top = cy) {
                drawCircle(color = glowColor.copy(alpha = 0.25f), radius = r * pulse)
                rotate(degrees = if (pu.type == PowerUpType.XEM_MEDAL) pu.age * 120f else 0f) {
                    val hex = Path().apply {
                        for (i in 0 until 6) {
                            val ang = Math.toRadians((i * 60 - 30).toDouble())
                            val px = cos(ang).toFloat() * r
                            val py = sin(ang).toFloat() * r
                            if (i == 0) moveTo(px, py) else lineTo(px, py)
                        }
                        close()
                    }
                    drawPath(hex, color = Color(0xFF0A1020))
                    drawPath(hex, color = glowColor, style = Stroke(width = 3.6f))
                }
                when (pu.type) {
                    PowerUpType.WEAPON -> {
                        drawLine(glowColor, Offset(0f, -r * 0.48f), Offset(0f, r * 0.45f), 4f)
                        drawLine(glowColor, Offset(-r * 0.34f, -r * 0.08f), Offset(0f, -r * 0.48f), 4f)
                        drawLine(glowColor, Offset(r * 0.34f, -r * 0.08f), Offset(0f, -r * 0.48f), 4f)
                    }
                    PowerUpType.SHIELD -> {
                        drawCircle(glowColor, radius = r * 0.36f, style = Stroke(width = 3.5f))
                    }
                    PowerUpType.BOMB -> {
                        drawCircle(glowColor, radius = r * 0.26f)
                    }
                    PowerUpType.XEM_MEDAL -> {
                        drawCircle(GoldBright, radius = r * 0.28f, style = Stroke(width = 3.2f))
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
                radius = pt.radius * w * (0.4f + alpha * 0.85f),
                center = Offset(pt.x * w, pt.y * h)
            )
        }
    }

    private fun DrawScope.drawShockwaves(w: Float, h: Float, shockwaves: List<Shockwave>) {
        for (sw in shockwaves) {
            val alpha = (sw.life / sw.maxLife).coerceIn(0f, 1f)
            val color = (if (sw.isGold) GoldBright else CyanBright).copy(alpha = alpha * 0.88f)
            drawCircle(
                color = color,
                radius = sw.radius * w,
                center = Offset(sw.x * w, sw.y * h),
                style = Stroke(width = 4f + alpha * 7f)
            )
        }
    }
}
