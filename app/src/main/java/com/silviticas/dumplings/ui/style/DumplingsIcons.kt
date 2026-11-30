/*
 * 本文件由 Material Icons 官方生成源码机械搬运而来，请勿手工编辑。
 *
 * 为什么要搬：项目只用到 20 个图标，却依赖 material-icons-extended（约 2080 个图标 × 5 种风格，
 * 合计 10415 个类、35MB aar，debug 包里撑出 21 个 dex）。把这 20 个图标的 path 数据直接内联，
 * 就能去掉那个依赖，图形与原来逐字一致（未做任何重绘）。
 *
 * 来源：androidx.compose.material:material-icons-extended-android:1.7.8 (sources)
 * Copyright 2025 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.silviticas.dumplings.ui.style

import androidx.compose.material.icons.materialIcon
import androidx.compose.material.icons.materialPath
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * 项目实际用到的图标集合。
 *
 * 命名规则：Material 里同名的不同风格（例如 Rounded.Link 与 Outlined.Link）加风格后缀区分，
 * 其余保持原名，调用处写 `DumplingsIcons.Xxx`。
 */
object DumplingsIcons {

    private var _roundedPassword: ImageVector? = null

    val Password: ImageVector
        get() {
            if (_roundedPassword != null) {
                return _roundedPassword!!
            }
            _roundedPassword = materialIcon(name = "Rounded.Password") {
                materialPath {
                    moveTo(3.0f, 17.0f)
                    horizontalLineToRelative(18.0f)
                    curveToRelative(0.55f, 0.0f, 1.0f, 0.45f, 1.0f, 1.0f)
                    verticalLineToRelative(0.0f)
                    curveToRelative(0.0f, 0.55f, -0.45f, 1.0f, -1.0f, 1.0f)
                    horizontalLineTo(3.0f)
                    curveToRelative(-0.55f, 0.0f, -1.0f, -0.45f, -1.0f, -1.0f)
                    verticalLineToRelative(0.0f)
                    curveTo(2.0f, 17.45f, 2.45f, 17.0f, 3.0f, 17.0f)
                    close()
                    moveTo(2.5f, 12.57f)
                    curveToRelative(0.36f, 0.21f, 0.82f, 0.08f, 1.03f, -0.28f)
                    lineTo(4.0f, 11.47f)
                    lineToRelative(0.48f, 0.83f)
                    curveToRelative(0.21f, 0.36f, 0.67f, 0.48f, 1.03f, 0.28f)
                    lineToRelative(0.0f, 0.0f)
                    curveToRelative(0.36f, -0.21f, 0.48f, -0.66f, 0.28f, -1.02f)
                    lineTo(5.3f, 10.72f)
                    horizontalLineToRelative(0.95f)
                    curveTo(6.66f, 10.72f, 7.0f, 10.38f, 7.0f, 9.97f)
                    verticalLineToRelative(0.0f)
                    curveToRelative(0.0f, -0.41f, -0.34f, -0.75f, -0.75f, -0.75f)
                    horizontalLineTo(5.3f)
                    lineTo(5.77f, 8.4f)
                    curveTo(5.98f, 8.04f, 5.86f, 7.58f, 5.5f, 7.37f)
                    lineToRelative(0.0f, 0.0f)
                    curveTo(5.14f, 7.17f, 4.68f, 7.29f, 4.47f, 7.65f)
                    lineTo(4.0f, 8.47f)
                    lineTo(3.53f, 7.65f)
                    curveTo(3.32f, 7.29f, 2.86f, 7.17f, 2.5f, 7.37f)
                    lineToRelative(0.0f, 0.0f)
                    curveTo(2.14f, 7.58f, 2.02f, 8.04f, 2.23f, 8.4f)
                    lineTo(2.7f, 9.22f)
                    horizontalLineTo(1.75f)
                    curveTo(1.34f, 9.22f, 1.0f, 9.56f, 1.0f, 9.97f)
                    verticalLineToRelative(0.0f)
                    curveToRelative(0.0f, 0.41f, 0.34f, 0.75f, 0.75f, 0.75f)
                    horizontalLineTo(2.7f)
                    lineToRelative(-0.48f, 0.83f)
                    curveTo(2.02f, 11.91f, 2.14f, 12.37f, 2.5f, 12.57f)
                    lineTo(2.5f, 12.57f)
                    close()
                    moveTo(10.5f, 12.57f)
                    lineTo(10.5f, 12.57f)
                    curveToRelative(0.36f, 0.21f, 0.82f, 0.08f, 1.03f, -0.28f)
                    lineTo(12.0f, 11.47f)
                    lineToRelative(0.48f, 0.83f)
                    curveToRelative(0.21f, 0.36f, 0.67f, 0.48f, 1.03f, 0.28f)
                    lineToRelative(0.0f, 0.0f)
                    curveToRelative(0.36f, -0.21f, 0.48f, -0.66f, 0.28f, -1.02f)
                    lineToRelative(-0.48f, -0.83f)
                    horizontalLineToRelative(0.95f)
                    curveToRelative(0.41f, 0.0f, 0.75f, -0.34f, 0.75f, -0.75f)
                    verticalLineToRelative(0.0f)
                    curveToRelative(0.0f, -0.41f, -0.34f, -0.75f, -0.75f, -0.75f)
                    horizontalLineTo(13.3f)
                    lineToRelative(0.47f, -0.82f)
                    curveToRelative(0.21f, -0.36f, 0.08f, -0.82f, -0.27f, -1.03f)
                    lineToRelative(0.0f, 0.0f)
                    curveToRelative(-0.36f, -0.21f, -0.82f, -0.08f, -1.02f, 0.27f)
                    lineTo(12.0f, 8.47f)
                    lineToRelative(-0.47f, -0.82f)
                    curveToRelative(-0.21f, -0.36f, -0.67f, -0.48f, -1.02f, -0.27f)
                    lineToRelative(0.0f, 0.0f)
                    curveToRelative(-0.36f, 0.21f, -0.48f, 0.67f, -0.27f, 1.03f)
                    lineToRelative(0.47f, 0.82f)
                    horizontalLineTo(9.75f)
                    curveTo(9.34f, 9.22f, 9.0f, 9.56f, 9.0f, 9.97f)
                    verticalLineToRelative(0.0f)
                    curveToRelative(0.0f, 0.41f, 0.34f, 0.75f, 0.75f, 0.75f)
                    horizontalLineToRelative(0.95f)
                    lineToRelative(-0.48f, 0.83f)
                    curveTo(10.02f, 11.91f, 10.14f, 12.37f, 10.5f, 12.57f)
                    close()
                    moveTo(23.0f, 9.97f)
                    curveToRelative(0.0f, -0.41f, -0.34f, -0.75f, -0.75f, -0.75f)
                    horizontalLineTo(21.3f)
                    lineToRelative(0.47f, -0.82f)
                    curveToRelative(0.21f, -0.36f, 0.08f, -0.82f, -0.27f, -1.03f)
                    lineToRelative(0.0f, 0.0f)
                    curveToRelative(-0.36f, -0.21f, -0.82f, -0.08f, -1.02f, 0.27f)
                    lineTo(20.0f, 8.47f)
                    lineToRelative(-0.47f, -0.82f)
                    curveToRelative(-0.21f, -0.36f, -0.67f, -0.48f, -1.02f, -0.27f)
                    lineToRelative(0.0f, 0.0f)
                    curveToRelative(-0.36f, 0.21f, -0.48f, 0.67f, -0.27f, 1.03f)
                    lineToRelative(0.47f, 0.82f)
                    horizontalLineToRelative(-0.95f)
                    curveTo(17.34f, 9.22f, 17.0f, 9.56f, 17.0f, 9.97f)
                    verticalLineToRelative(0.0f)
                    curveToRelative(0.0f, 0.41f, 0.34f, 0.75f, 0.75f, 0.75f)
                    horizontalLineToRelative(0.95f)
                    lineToRelative(-0.48f, 0.83f)
                    curveToRelative(-0.21f, 0.36f, -0.08f, 0.82f, 0.28f, 1.02f)
                    lineToRelative(0.0f, 0.0f)
                    curveToRelative(0.36f, 0.21f, 0.82f, 0.08f, 1.03f, -0.28f)
                    lineTo(20.0f, 11.47f)
                    lineToRelative(0.48f, 0.83f)
                    curveToRelative(0.21f, 0.36f, 0.67f, 0.48f, 1.03f, 0.28f)
                    lineToRelative(0.0f, 0.0f)
                    curveToRelative(0.36f, -0.21f, 0.48f, -0.66f, 0.28f, -1.02f)
                    lineToRelative(-0.48f, -0.83f)
                    horizontalLineToRelative(0.95f)
                    curveTo(22.66f, 10.72f, 23.0f, 10.38f, 23.0f, 9.97f)
                    lineTo(23.0f, 9.97f)
                    close()
                }
            }
            return _roundedPassword!!
        }

    private var _roundedArrowBackIosNew: ImageVector? = null

    val ArrowBackIosNew: ImageVector
        get() {
            if (_roundedArrowBackIosNew != null) {
                return _roundedArrowBackIosNew!!
            }
            _roundedArrowBackIosNew = materialIcon(name = "Rounded.ArrowBackIosNew") {
                materialPath {
                    moveTo(16.88f, 2.88f)
                    lineTo(16.88f, 2.88f)
                    curveToRelative(-0.49f, -0.49f, -1.28f, -0.49f, -1.77f, 0.0f)
                    lineToRelative(-8.41f, 8.41f)
                    curveToRelative(-0.39f, 0.39f, -0.39f, 1.02f, 0.0f, 1.41f)
                    lineToRelative(8.41f, 8.41f)
                    curveToRelative(0.49f, 0.49f, 1.28f, 0.49f, 1.77f, 0.0f)
                    lineToRelative(0.0f, 0.0f)
                    curveToRelative(0.49f, -0.49f, 0.49f, -1.28f, 0.0f, -1.77f)
                    lineTo(9.54f, 12.0f)
                    lineToRelative(7.35f, -7.35f)
                    curveTo(17.37f, 4.16f, 17.37f, 3.37f, 16.88f, 2.88f)
                    close()
                }
            }
            return _roundedArrowBackIosNew!!
        }

    private var _roundedVisibilityOff: ImageVector? = null

    val VisibilityOff: ImageVector
        get() {
            if (_roundedVisibilityOff != null) {
                return _roundedVisibilityOff!!
            }
            _roundedVisibilityOff = materialIcon(name = "Rounded.VisibilityOff") {
                materialPath {
                    moveTo(12.0f, 6.5f)
                    curveToRelative(2.76f, 0.0f, 5.0f, 2.24f, 5.0f, 5.0f)
                    curveToRelative(0.0f, 0.51f, -0.1f, 1.0f, -0.24f, 1.46f)
                    lineToRelative(3.06f, 3.06f)
                    curveToRelative(1.39f, -1.23f, 2.49f, -2.77f, 3.18f, -4.53f)
                    curveTo(21.27f, 7.11f, 17.0f, 4.0f, 12.0f, 4.0f)
                    curveToRelative(-1.27f, 0.0f, -2.49f, 0.2f, -3.64f, 0.57f)
                    lineToRelative(2.17f, 2.17f)
                    curveToRelative(0.47f, -0.14f, 0.96f, -0.24f, 1.47f, -0.24f)
                    close()
                    moveTo(2.71f, 3.16f)
                    curveToRelative(-0.39f, 0.39f, -0.39f, 1.02f, 0.0f, 1.41f)
                    lineToRelative(1.97f, 1.97f)
                    curveTo(3.06f, 7.83f, 1.77f, 9.53f, 1.0f, 11.5f)
                    curveTo(2.73f, 15.89f, 7.0f, 19.0f, 12.0f, 19.0f)
                    curveToRelative(1.52f, 0.0f, 2.97f, -0.3f, 4.31f, -0.82f)
                    lineToRelative(2.72f, 2.72f)
                    curveToRelative(0.39f, 0.39f, 1.02f, 0.39f, 1.41f, 0.0f)
                    curveToRelative(0.39f, -0.39f, 0.39f, -1.02f, 0.0f, -1.41f)
                    lineTo(4.13f, 3.16f)
                    curveToRelative(-0.39f, -0.39f, -1.03f, -0.39f, -1.42f, 0.0f)
                    close()
                    moveTo(12.0f, 16.5f)
                    curveToRelative(-2.76f, 0.0f, -5.0f, -2.24f, -5.0f, -5.0f)
                    curveToRelative(0.0f, -0.77f, 0.18f, -1.5f, 0.49f, -2.14f)
                    lineToRelative(1.57f, 1.57f)
                    curveToRelative(-0.03f, 0.18f, -0.06f, 0.37f, -0.06f, 0.57f)
                    curveToRelative(0.0f, 1.66f, 1.34f, 3.0f, 3.0f, 3.0f)
                    curveToRelative(0.2f, 0.0f, 0.38f, -0.03f, 0.57f, -0.07f)
                    lineTo(14.14f, 16.0f)
                    curveToRelative(-0.65f, 0.32f, -1.37f, 0.5f, -2.14f, 0.5f)
                    close()
                    moveTo(14.97f, 11.17f)
                    curveToRelative(-0.15f, -1.4f, -1.25f, -2.49f, -2.64f, -2.64f)
                    lineToRelative(2.64f, 2.64f)
                    close()
                }
            }
            return _roundedVisibilityOff!!
        }

    private var _roundedVisibility: ImageVector? = null

    val Visibility: ImageVector
        get() {
            if (_roundedVisibility != null) {
                return _roundedVisibility!!
            }
            _roundedVisibility = materialIcon(name = "Rounded.Visibility") {
                materialPath {
                    moveTo(12.0f, 4.0f)
                    curveTo(7.0f, 4.0f, 2.73f, 7.11f, 1.0f, 11.5f)
                    curveTo(2.73f, 15.89f, 7.0f, 19.0f, 12.0f, 19.0f)
                    reflectiveCurveToRelative(9.27f, -3.11f, 11.0f, -7.5f)
                    curveTo(21.27f, 7.11f, 17.0f, 4.0f, 12.0f, 4.0f)
                    close()
                    moveTo(12.0f, 16.5f)
                    curveToRelative(-2.76f, 0.0f, -5.0f, -2.24f, -5.0f, -5.0f)
                    reflectiveCurveToRelative(2.24f, -5.0f, 5.0f, -5.0f)
                    reflectiveCurveToRelative(5.0f, 2.24f, 5.0f, 5.0f)
                    reflectiveCurveToRelative(-2.24f, 5.0f, -5.0f, 5.0f)
                    close()
                    moveTo(12.0f, 8.5f)
                    curveToRelative(-1.66f, 0.0f, -3.0f, 1.34f, -3.0f, 3.0f)
                    reflectiveCurveToRelative(1.34f, 3.0f, 3.0f, 3.0f)
                    reflectiveCurveToRelative(3.0f, -1.34f, 3.0f, -3.0f)
                    reflectiveCurveToRelative(-1.34f, -3.0f, -3.0f, -3.0f)
                    close()
                }
            }
            return _roundedVisibility!!
        }

    private var _roundedQrCode2: ImageVector? = null

    val QrCode2: ImageVector
        get() {
            if (_roundedQrCode2 != null) {
                return _roundedQrCode2!!
            }
            _roundedQrCode2 = materialIcon(name = "Rounded.QrCode2") {
                materialPath {
                    moveTo(15.0f, 21.0f)
                    horizontalLineToRelative(-2.0f)
                    verticalLineToRelative(-2.0f)
                    horizontalLineToRelative(2.0f)
                    verticalLineTo(21.0f)
                    close()
                    moveTo(13.0f, 14.0f)
                    horizontalLineToRelative(-2.0f)
                    verticalLineToRelative(5.0f)
                    horizontalLineToRelative(2.0f)
                    verticalLineTo(14.0f)
                    close()
                    moveTo(21.0f, 12.0f)
                    horizontalLineToRelative(-2.0f)
                    verticalLineToRelative(4.0f)
                    horizontalLineToRelative(2.0f)
                    verticalLineTo(12.0f)
                    close()
                    moveTo(19.0f, 10.0f)
                    horizontalLineToRelative(-2.0f)
                    verticalLineToRelative(2.0f)
                    horizontalLineToRelative(2.0f)
                    verticalLineTo(10.0f)
                    close()
                    moveTo(7.0f, 12.0f)
                    horizontalLineTo(5.0f)
                    verticalLineToRelative(2.0f)
                    horizontalLineToRelative(2.0f)
                    verticalLineTo(12.0f)
                    close()
                    moveTo(5.0f, 10.0f)
                    horizontalLineTo(3.0f)
                    verticalLineToRelative(2.0f)
                    horizontalLineToRelative(2.0f)
                    verticalLineTo(10.0f)
                    close()
                    moveTo(12.0f, 5.0f)
                    horizontalLineToRelative(2.0f)
                    verticalLineTo(3.0f)
                    horizontalLineToRelative(-2.0f)
                    verticalLineTo(5.0f)
                    close()
                    moveTo(4.5f, 4.5f)
                    verticalLineToRelative(3.0f)
                    horizontalLineToRelative(3.0f)
                    verticalLineToRelative(-3.0f)
                    horizontalLineTo(4.5f)
                    close()
                    moveTo(8.0f, 9.0f)
                    horizontalLineTo(4.0f)
                    curveTo(3.45f, 9.0f, 3.0f, 8.55f, 3.0f, 8.0f)
                    verticalLineTo(4.0f)
                    curveToRelative(0.0f, -0.55f, 0.45f, -1.0f, 1.0f, -1.0f)
                    horizontalLineToRelative(4.0f)
                    curveToRelative(0.55f, 0.0f, 1.0f, 0.45f, 1.0f, 1.0f)
                    verticalLineToRelative(4.0f)
                    curveTo(9.0f, 8.55f, 8.55f, 9.0f, 8.0f, 9.0f)
                    close()
                    moveTo(4.5f, 16.5f)
                    verticalLineToRelative(3.0f)
                    horizontalLineToRelative(3.0f)
                    verticalLineToRelative(-3.0f)
                    horizontalLineTo(4.5f)
                    close()
                    moveTo(8.0f, 21.0f)
                    horizontalLineTo(4.0f)
                    curveToRelative(-0.55f, 0.0f, -1.0f, -0.45f, -1.0f, -1.0f)
                    verticalLineToRelative(-4.0f)
                    curveToRelative(0.0f, -0.55f, 0.45f, -1.0f, 1.0f, -1.0f)
                    horizontalLineToRelative(4.0f)
                    curveToRelative(0.55f, 0.0f, 1.0f, 0.45f, 1.0f, 1.0f)
                    verticalLineToRelative(4.0f)
                    curveTo(9.0f, 20.55f, 8.55f, 21.0f, 8.0f, 21.0f)
                    close()
                    moveTo(16.5f, 4.5f)
                    verticalLineToRelative(3.0f)
                    horizontalLineToRelative(3.0f)
                    verticalLineToRelative(-3.0f)
                    horizontalLineTo(16.5f)
                    close()
                    moveTo(20.0f, 9.0f)
                    horizontalLineToRelative(-4.0f)
                    curveToRelative(-0.55f, 0.0f, -1.0f, -0.45f, -1.0f, -1.0f)
                    verticalLineTo(4.0f)
                    curveToRelative(0.0f, -0.55f, 0.45f, -1.0f, 1.0f, -1.0f)
                    horizontalLineToRelative(4.0f)
                    curveToRelative(0.55f, 0.0f, 1.0f, 0.45f, 1.0f, 1.0f)
                    verticalLineToRelative(4.0f)
                    curveTo(21.0f, 8.55f, 20.55f, 9.0f, 20.0f, 9.0f)
                    close()
                    moveTo(19.0f, 19.0f)
                    verticalLineToRelative(-3.0f)
                    lineToRelative(-4.0f, 0.0f)
                    verticalLineToRelative(2.0f)
                    horizontalLineToRelative(2.0f)
                    verticalLineToRelative(3.0f)
                    horizontalLineToRelative(4.0f)
                    verticalLineToRelative(-2.0f)
                    horizontalLineTo(19.0f)
                    close()
                    moveTo(17.0f, 12.0f)
                    lineToRelative(-4.0f, 0.0f)
                    verticalLineToRelative(2.0f)
                    horizontalLineToRelative(4.0f)
                    verticalLineTo(12.0f)
                    close()
                    moveTo(13.0f, 10.0f)
                    horizontalLineTo(7.0f)
                    verticalLineToRelative(2.0f)
                    horizontalLineToRelative(2.0f)
                    verticalLineToRelative(2.0f)
                    horizontalLineToRelative(2.0f)
                    verticalLineToRelative(-2.0f)
                    horizontalLineToRelative(2.0f)
                    verticalLineTo(10.0f)
                    close()
                    moveTo(14.0f, 9.0f)
                    verticalLineTo(7.0f)
                    horizontalLineToRelative(-2.0f)
                    verticalLineTo(5.0f)
                    horizontalLineToRelative(-2.0f)
                    verticalLineToRelative(4.0f)
                    lineTo(14.0f, 9.0f)
                    close()
                    moveTo(6.75f, 5.25f)
                    horizontalLineToRelative(-1.5f)
                    verticalLineToRelative(1.5f)
                    horizontalLineToRelative(1.5f)
                    verticalLineTo(5.25f)
                    close()
                    moveTo(6.75f, 17.25f)
                    horizontalLineToRelative(-1.5f)
                    verticalLineToRelative(1.5f)
                    horizontalLineToRelative(1.5f)
                    verticalLineTo(17.25f)
                    close()
                    moveTo(18.75f, 5.25f)
                    horizontalLineToRelative(-1.5f)
                    verticalLineToRelative(1.5f)
                    horizontalLineToRelative(1.5f)
                    verticalLineTo(5.25f)
                    close()
                }
            }
            return _roundedQrCode2!!
        }

    private var _roundedKey: ImageVector? = null

    val Key: ImageVector
        get() {
            if (_roundedKey != null) {
                return _roundedKey!!
            }
            _roundedKey = materialIcon(name = "Rounded.Key") {
                materialPath {
                    moveTo(20.59f, 10.0f)
                    horizontalLineToRelative(-7.94f)
                    curveTo(11.7f, 7.31f, 8.89f, 5.5f, 5.77f, 6.12f)
                    curveToRelative(-2.29f, 0.46f, -4.15f, 2.3f, -4.63f, 4.58f)
                    curveTo(0.32f, 14.58f, 3.26f, 18.0f, 7.0f, 18.0f)
                    curveToRelative(2.61f, 0.0f, 4.83f, -1.67f, 5.65f, -4.0f)
                    horizontalLineTo(13.0f)
                    lineToRelative(1.29f, 1.29f)
                    curveToRelative(0.39f, 0.39f, 1.02f, 0.39f, 1.41f, 0.0f)
                    lineTo(17.0f, 14.0f)
                    lineToRelative(1.29f, 1.29f)
                    curveToRelative(0.39f, 0.39f, 1.03f, 0.39f, 1.42f, 0.0f)
                    lineToRelative(2.59f, -2.61f)
                    curveToRelative(0.39f, -0.39f, 0.39f, -1.03f, -0.01f, -1.42f)
                    lineToRelative(-0.99f, -0.97f)
                    curveTo(21.1f, 10.1f, 20.85f, 10.0f, 20.59f, 10.0f)
                    close()
                    moveTo(7.0f, 15.0f)
                    curveToRelative(-1.65f, 0.0f, -3.0f, -1.35f, -3.0f, -3.0f)
                    curveToRelative(0.0f, -1.65f, 1.35f, -3.0f, 3.0f, -3.0f)
                    reflectiveCurveToRelative(3.0f, 1.35f, 3.0f, 3.0f)
                    curveTo(10.0f, 13.65f, 8.65f, 15.0f, 7.0f, 15.0f)
                    close()
                }
            }
            return _roundedKey!!
        }

    private var _roundedFingerprint: ImageVector? = null

    val Fingerprint: ImageVector
        get() {
            if (_roundedFingerprint != null) {
                return _roundedFingerprint!!
            }
            _roundedFingerprint = materialIcon(name = "Rounded.Fingerprint") {
                materialPath {
                    moveTo(17.81f, 4.47f)
                    curveToRelative(-0.08f, 0.0f, -0.16f, -0.02f, -0.23f, -0.06f)
                    curveTo(15.66f, 3.42f, 14.0f, 3.0f, 12.01f, 3.0f)
                    curveToRelative(-1.98f, 0.0f, -3.86f, 0.47f, -5.57f, 1.41f)
                    curveToRelative(-0.24f, 0.13f, -0.54f, 0.04f, -0.68f, -0.2f)
                    curveToRelative(-0.13f, -0.24f, -0.04f, -0.55f, 0.2f, -0.68f)
                    curveTo(7.82f, 2.52f, 9.86f, 2.0f, 12.01f, 2.0f)
                    curveToRelative(2.13f, 0.0f, 3.99f, 0.47f, 6.03f, 1.52f)
                    curveToRelative(0.25f, 0.13f, 0.34f, 0.43f, 0.21f, 0.67f)
                    curveToRelative(-0.09f, 0.18f, -0.26f, 0.28f, -0.44f, 0.28f)
                    close()
                    moveTo(3.5f, 9.72f)
                    curveToRelative(-0.1f, 0.0f, -0.2f, -0.03f, -0.29f, -0.09f)
                    curveToRelative(-0.23f, -0.16f, -0.28f, -0.47f, -0.12f, -0.7f)
                    curveToRelative(0.99f, -1.4f, 2.25f, -2.5f, 3.75f, -3.27f)
                    curveTo(9.98f, 4.04f, 14.0f, 4.03f, 17.15f, 5.65f)
                    curveToRelative(1.5f, 0.77f, 2.76f, 1.86f, 3.75f, 3.25f)
                    curveToRelative(0.16f, 0.22f, 0.11f, 0.54f, -0.12f, 0.7f)
                    curveToRelative(-0.23f, 0.16f, -0.54f, 0.11f, -0.7f, -0.12f)
                    curveToRelative(-0.9f, -1.26f, -2.04f, -2.25f, -3.39f, -2.94f)
                    curveToRelative(-2.87f, -1.47f, -6.54f, -1.47f, -9.4f, 0.01f)
                    curveToRelative(-1.36f, 0.7f, -2.5f, 1.7f, -3.4f, 2.96f)
                    curveToRelative(-0.08f, 0.14f, -0.23f, 0.21f, -0.39f, 0.21f)
                    close()
                    moveTo(9.75f, 21.79f)
                    curveToRelative(-0.13f, 0.0f, -0.26f, -0.05f, -0.35f, -0.15f)
                    curveToRelative(-0.87f, -0.87f, -1.34f, -1.43f, -2.01f, -2.64f)
                    curveToRelative(-0.69f, -1.23f, -1.05f, -2.73f, -1.05f, -4.34f)
                    curveToRelative(0.0f, -2.97f, 2.54f, -5.39f, 5.66f, -5.39f)
                    reflectiveCurveToRelative(5.66f, 2.42f, 5.66f, 5.39f)
                    curveToRelative(0.0f, 0.28f, -0.22f, 0.5f, -0.5f, 0.5f)
                    reflectiveCurveToRelative(-0.5f, -0.22f, -0.5f, -0.5f)
                    curveToRelative(0.0f, -2.42f, -2.09f, -4.39f, -4.66f, -4.39f)
                    reflectiveCurveToRelative(-4.66f, 1.97f, -4.66f, 4.39f)
                    curveToRelative(0.0f, 1.44f, 0.32f, 2.77f, 0.93f, 3.85f)
                    curveToRelative(0.64f, 1.15f, 1.08f, 1.64f, 1.85f, 2.42f)
                    curveToRelative(0.19f, 0.2f, 0.19f, 0.51f, 0.0f, 0.71f)
                    curveToRelative(-0.11f, 0.1f, -0.24f, 0.15f, -0.37f, 0.15f)
                    close()
                    moveTo(16.92f, 19.94f)
                    curveToRelative(-1.19f, 0.0f, -2.24f, -0.3f, -3.1f, -0.89f)
                    curveToRelative(-1.49f, -1.01f, -2.38f, -2.65f, -2.38f, -4.39f)
                    curveToRelative(0.0f, -0.28f, 0.22f, -0.5f, 0.5f, -0.5f)
                    reflectiveCurveToRelative(0.5f, 0.22f, 0.5f, 0.5f)
                    curveToRelative(0.0f, 1.41f, 0.72f, 2.74f, 1.94f, 3.56f)
                    curveToRelative(0.71f, 0.48f, 1.54f, 0.71f, 2.54f, 0.71f)
                    curveToRelative(0.24f, 0.0f, 0.64f, -0.03f, 1.04f, -0.1f)
                    curveToRelative(0.27f, -0.05f, 0.53f, 0.13f, 0.58f, 0.41f)
                    curveToRelative(0.05f, 0.27f, -0.13f, 0.53f, -0.41f, 0.58f)
                    curveToRelative(-0.57f, 0.11f, -1.07f, 0.12f, -1.21f, 0.12f)
                    close()
                    moveTo(14.91f, 22.0f)
                    curveToRelative(-0.04f, 0.0f, -0.09f, -0.01f, -0.13f, -0.02f)
                    curveToRelative(-1.59f, -0.44f, -2.63f, -1.03f, -3.72f, -2.1f)
                    curveToRelative(-1.4f, -1.39f, -2.17f, -3.24f, -2.17f, -5.22f)
                    curveToRelative(0.0f, -1.62f, 1.38f, -2.94f, 3.08f, -2.94f)
                    reflectiveCurveToRelative(3.08f, 1.32f, 3.08f, 2.94f)
                    curveToRelative(0.0f, 1.07f, 0.93f, 1.94f, 2.08f, 1.94f)
                    reflectiveCurveToRelative(2.08f, -0.87f, 2.08f, -1.94f)
                    curveToRelative(0.0f, -3.77f, -3.25f, -6.83f, -7.25f, -6.83f)
                    curveToRelative(-2.84f, 0.0f, -5.44f, 1.58f, -6.61f, 4.03f)
                    curveToRelative(-0.39f, 0.81f, -0.59f, 1.76f, -0.59f, 2.8f)
                    curveToRelative(0.0f, 0.78f, 0.07f, 2.01f, 0.67f, 3.61f)
                    curveToRelative(0.1f, 0.26f, -0.03f, 0.55f, -0.29f, 0.64f)
                    curveToRelative(-0.26f, 0.1f, -0.55f, -0.04f, -0.64f, -0.29f)
                    curveToRelative(-0.49f, -1.31f, -0.73f, -2.61f, -0.73f, -3.96f)
                    curveToRelative(0.0f, -1.2f, 0.23f, -2.29f, 0.68f, -3.24f)
                    curveToRelative(1.33f, -2.79f, 4.28f, -4.6f, 7.51f, -4.6f)
                    curveToRelative(4.55f, 0.0f, 8.25f, 3.51f, 8.25f, 7.83f)
                    curveToRelative(0.0f, 1.62f, -1.38f, 2.94f, -3.08f, 2.94f)
                    reflectiveCurveToRelative(-3.08f, -1.32f, -3.08f, -2.94f)
                    curveToRelative(0.0f, -1.07f, -0.93f, -1.94f, -2.08f, -1.94f)
                    reflectiveCurveToRelative(-2.08f, 0.87f, -2.08f, 1.94f)
                    curveToRelative(0.0f, 1.71f, 0.66f, 3.31f, 1.87f, 4.51f)
                    curveToRelative(0.95f, 0.94f, 1.86f, 1.46f, 3.27f, 1.85f)
                    curveToRelative(0.27f, 0.07f, 0.42f, 0.35f, 0.35f, 0.61f)
                    curveToRelative(-0.05f, 0.23f, -0.26f, 0.38f, -0.47f, 0.38f)
                    close()
                }
            }
            return _roundedFingerprint!!
        }

    private var _roundedContentCopy: ImageVector? = null

    val ContentCopy: ImageVector
        get() {
            if (_roundedContentCopy != null) {
                return _roundedContentCopy!!
            }
            _roundedContentCopy = materialIcon(name = "Rounded.ContentCopy") {
                materialPath {
                    moveTo(15.0f, 20.0f)
                    horizontalLineTo(5.0f)
                    verticalLineTo(7.0f)
                    curveToRelative(0.0f, -0.55f, -0.45f, -1.0f, -1.0f, -1.0f)
                    horizontalLineToRelative(0.0f)
                    curveTo(3.45f, 6.0f, 3.0f, 6.45f, 3.0f, 7.0f)
                    verticalLineToRelative(13.0f)
                    curveToRelative(0.0f, 1.1f, 0.9f, 2.0f, 2.0f, 2.0f)
                    horizontalLineToRelative(10.0f)
                    curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
                    verticalLineToRelative(0.0f)
                    curveTo(16.0f, 20.45f, 15.55f, 20.0f, 15.0f, 20.0f)
                    close()
                    moveTo(20.0f, 16.0f)
                    verticalLineTo(4.0f)
                    curveToRelative(0.0f, -1.1f, -0.9f, -2.0f, -2.0f, -2.0f)
                    horizontalLineTo(9.0f)
                    curveTo(7.9f, 2.0f, 7.0f, 2.9f, 7.0f, 4.0f)
                    verticalLineToRelative(12.0f)
                    curveToRelative(0.0f, 1.1f, 0.9f, 2.0f, 2.0f, 2.0f)
                    horizontalLineToRelative(9.0f)
                    curveTo(19.1f, 18.0f, 20.0f, 17.1f, 20.0f, 16.0f)
                    close()
                    moveTo(18.0f, 16.0f)
                    horizontalLineTo(9.0f)
                    verticalLineTo(4.0f)
                    horizontalLineToRelative(9.0f)
                    verticalLineTo(16.0f)
                    close()
                }
            }
            return _roundedContentCopy!!
        }

    private var _twotoneContentCopyTwoTone: ImageVector? = null

    val ContentCopyTwoTone: ImageVector
        get() {
            if (_twotoneContentCopyTwoTone != null) {
                return _twotoneContentCopyTwoTone!!
            }
            _twotoneContentCopyTwoTone = materialIcon(name = "TwoTone.ContentCopy") {
                materialPath(fillAlpha = 0.3f, strokeAlpha = 0.3f) {
                    moveTo(8.0f, 7.0f)
                    horizontalLineToRelative(11.0f)
                    verticalLineToRelative(14.0f)
                    horizontalLineTo(8.0f)
                    close()
                }
                materialPath {
                    moveTo(16.0f, 1.0f)
                    lineTo(4.0f, 1.0f)
                    curveToRelative(-1.1f, 0.0f, -2.0f, 0.9f, -2.0f, 2.0f)
                    verticalLineToRelative(14.0f)
                    horizontalLineToRelative(2.0f)
                    lineTo(4.0f, 3.0f)
                    horizontalLineToRelative(12.0f)
                    lineTo(16.0f, 1.0f)
                    close()
                    moveTo(19.0f, 5.0f)
                    lineTo(8.0f, 5.0f)
                    curveToRelative(-1.1f, 0.0f, -2.0f, 0.9f, -2.0f, 2.0f)
                    verticalLineToRelative(14.0f)
                    curveToRelative(0.0f, 1.1f, 0.9f, 2.0f, 2.0f, 2.0f)
                    horizontalLineToRelative(11.0f)
                    curveToRelative(1.1f, 0.0f, 2.0f, -0.9f, 2.0f, -2.0f)
                    lineTo(21.0f, 7.0f)
                    curveToRelative(0.0f, -1.1f, -0.9f, -2.0f, -2.0f, -2.0f)
                    close()
                    moveTo(19.0f, 21.0f)
                    lineTo(8.0f, 21.0f)
                    lineTo(8.0f, 7.0f)
                    horizontalLineToRelative(11.0f)
                    verticalLineToRelative(14.0f)
                    close()
                }
            }
            return _twotoneContentCopyTwoTone!!
        }

    private var _roundedSort: ImageVector? = null

    val Sort: ImageVector
        get() {
            if (_roundedSort != null) {
                return _roundedSort!!
            }
            _roundedSort = materialIcon(name = "Rounded.Sort") {
                materialPath {
                    moveTo(4.0f, 18.0f)
                    horizontalLineToRelative(4.0f)
                    curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
                    reflectiveCurveToRelative(-0.45f, -1.0f, -1.0f, -1.0f)
                    lineTo(4.0f, 16.0f)
                    curveToRelative(-0.55f, 0.0f, -1.0f, 0.45f, -1.0f, 1.0f)
                    reflectiveCurveToRelative(0.45f, 1.0f, 1.0f, 1.0f)
                    close()
                    moveTo(3.0f, 7.0f)
                    curveToRelative(0.0f, 0.55f, 0.45f, 1.0f, 1.0f, 1.0f)
                    horizontalLineToRelative(16.0f)
                    curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
                    reflectiveCurveToRelative(-0.45f, -1.0f, -1.0f, -1.0f)
                    lineTo(4.0f, 6.0f)
                    curveToRelative(-0.55f, 0.0f, -1.0f, 0.45f, -1.0f, 1.0f)
                    close()
                    moveTo(4.0f, 13.0f)
                    horizontalLineToRelative(10.0f)
                    curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
                    reflectiveCurveToRelative(-0.45f, -1.0f, -1.0f, -1.0f)
                    lineTo(4.0f, 11.0f)
                    curveToRelative(-0.55f, 0.0f, -1.0f, 0.45f, -1.0f, 1.0f)
                    reflectiveCurveToRelative(0.45f, 1.0f, 1.0f, 1.0f)
                    close()
                }
            }
            return _roundedSort!!
        }

    private var _roundedLink: ImageVector? = null

    val Link: ImageVector
        get() {
            if (_roundedLink != null) {
                return _roundedLink!!
            }
            _roundedLink = materialIcon(name = "Rounded.Link") {
                materialPath {
                    moveTo(17.0f, 7.0f)
                    horizontalLineToRelative(-3.0f)
                    curveToRelative(-0.55f, 0.0f, -1.0f, 0.45f, -1.0f, 1.0f)
                    reflectiveCurveToRelative(0.45f, 1.0f, 1.0f, 1.0f)
                    horizontalLineToRelative(3.0f)
                    curveToRelative(1.65f, 0.0f, 3.0f, 1.35f, 3.0f, 3.0f)
                    reflectiveCurveToRelative(-1.35f, 3.0f, -3.0f, 3.0f)
                    horizontalLineToRelative(-3.0f)
                    curveToRelative(-0.55f, 0.0f, -1.0f, 0.45f, -1.0f, 1.0f)
                    curveToRelative(0.0f, 0.55f, 0.45f, 1.0f, 1.0f, 1.0f)
                    horizontalLineToRelative(3.0f)
                    curveToRelative(2.76f, 0.0f, 5.0f, -2.24f, 5.0f, -5.0f)
                    reflectiveCurveTo(19.76f, 7.0f, 17.0f, 7.0f)
                    close()
                    moveTo(8.0f, 12.0f)
                    curveToRelative(0.0f, 0.55f, 0.45f, 1.0f, 1.0f, 1.0f)
                    horizontalLineToRelative(6.0f)
                    curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
                    reflectiveCurveToRelative(-0.45f, -1.0f, -1.0f, -1.0f)
                    horizontalLineTo(9.0f)
                    curveTo(8.45f, 11.0f, 8.0f, 11.45f, 8.0f, 12.0f)
                    close()
                    moveTo(10.0f, 15.0f)
                    horizontalLineTo(7.0f)
                    curveToRelative(-1.65f, 0.0f, -3.0f, -1.35f, -3.0f, -3.0f)
                    reflectiveCurveToRelative(1.35f, -3.0f, 3.0f, -3.0f)
                    horizontalLineToRelative(3.0f)
                    curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
                    reflectiveCurveToRelative(-0.45f, -1.0f, -1.0f, -1.0f)
                    horizontalLineTo(7.0f)
                    curveToRelative(-2.76f, 0.0f, -5.0f, 2.24f, -5.0f, 5.0f)
                    reflectiveCurveToRelative(2.24f, 5.0f, 5.0f, 5.0f)
                    horizontalLineToRelative(3.0f)
                    curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
                    curveTo(11.0f, 15.45f, 10.55f, 15.0f, 10.0f, 15.0f)
                    close()
                }
            }
            return _roundedLink!!
        }

    private var _roundedHelpOutline: ImageVector? = null

    val HelpOutline: ImageVector
        get() {
            if (_roundedHelpOutline != null) {
                return _roundedHelpOutline!!
            }
            _roundedHelpOutline = materialIcon(name = "Rounded.HelpOutline") {
                materialPath {
                    moveTo(12.0f, 2.0f)
                    curveTo(6.48f, 2.0f, 2.0f, 6.48f, 2.0f, 12.0f)
                    reflectiveCurveToRelative(4.48f, 10.0f, 10.0f, 10.0f)
                    reflectiveCurveToRelative(10.0f, -4.48f, 10.0f, -10.0f)
                    reflectiveCurveTo(17.52f, 2.0f, 12.0f, 2.0f)
                    close()
                    moveTo(12.0f, 20.0f)
                    curveToRelative(-4.41f, 0.0f, -8.0f, -3.59f, -8.0f, -8.0f)
                    reflectiveCurveToRelative(3.59f, -8.0f, 8.0f, -8.0f)
                    reflectiveCurveToRelative(8.0f, 3.59f, 8.0f, 8.0f)
                    reflectiveCurveToRelative(-3.59f, 8.0f, -8.0f, 8.0f)
                    close()
                    moveTo(11.0f, 16.0f)
                    horizontalLineToRelative(2.0f)
                    verticalLineToRelative(2.0f)
                    horizontalLineToRelative(-2.0f)
                    close()
                    moveTo(12.61f, 6.04f)
                    curveToRelative(-2.06f, -0.3f, -3.88f, 0.97f, -4.43f, 2.79f)
                    curveToRelative(-0.18f, 0.58f, 0.26f, 1.17f, 0.87f, 1.17f)
                    horizontalLineToRelative(0.2f)
                    curveToRelative(0.41f, 0.0f, 0.74f, -0.29f, 0.88f, -0.67f)
                    curveToRelative(0.32f, -0.89f, 1.27f, -1.5f, 2.3f, -1.28f)
                    curveToRelative(0.95f, 0.2f, 1.65f, 1.13f, 1.57f, 2.1f)
                    curveToRelative(-0.1f, 1.34f, -1.62f, 1.63f, -2.45f, 2.88f)
                    curveToRelative(0.0f, 0.01f, -0.01f, 0.01f, -0.01f, 0.02f)
                    curveToRelative(-0.01f, 0.02f, -0.02f, 0.03f, -0.03f, 0.05f)
                    curveToRelative(-0.09f, 0.15f, -0.18f, 0.32f, -0.25f, 0.5f)
                    curveToRelative(-0.01f, 0.03f, -0.03f, 0.05f, -0.04f, 0.08f)
                    curveToRelative(-0.01f, 0.02f, -0.01f, 0.04f, -0.02f, 0.07f)
                    curveToRelative(-0.12f, 0.34f, -0.2f, 0.75f, -0.2f, 1.25f)
                    horizontalLineToRelative(2.0f)
                    curveToRelative(0.0f, -0.42f, 0.11f, -0.77f, 0.28f, -1.07f)
                    curveToRelative(0.02f, -0.03f, 0.03f, -0.06f, 0.05f, -0.09f)
                    curveToRelative(0.08f, -0.14f, 0.18f, -0.27f, 0.28f, -0.39f)
                    curveToRelative(0.01f, -0.01f, 0.02f, -0.03f, 0.03f, -0.04f)
                    curveToRelative(0.1f, -0.12f, 0.21f, -0.23f, 0.33f, -0.34f)
                    curveToRelative(0.96f, -0.91f, 2.26f, -1.65f, 1.99f, -3.56f)
                    curveToRelative(-0.24f, -1.74f, -1.61f, -3.21f, -3.35f, -3.47f)
                    close()
                }
            }
            return _roundedHelpOutline!!
        }

    private var _outlinedLinkOutlined: ImageVector? = null

    val LinkOutlined: ImageVector
        get() {
            if (_outlinedLinkOutlined != null) {
                return _outlinedLinkOutlined!!
            }
            _outlinedLinkOutlined = materialIcon(name = "Outlined.Link") {
                materialPath {
                    moveTo(17.0f, 7.0f)
                    horizontalLineToRelative(-4.0f)
                    verticalLineToRelative(2.0f)
                    horizontalLineToRelative(4.0f)
                    curveToRelative(1.65f, 0.0f, 3.0f, 1.35f, 3.0f, 3.0f)
                    reflectiveCurveToRelative(-1.35f, 3.0f, -3.0f, 3.0f)
                    horizontalLineToRelative(-4.0f)
                    verticalLineToRelative(2.0f)
                    horizontalLineToRelative(4.0f)
                    curveToRelative(2.76f, 0.0f, 5.0f, -2.24f, 5.0f, -5.0f)
                    reflectiveCurveToRelative(-2.24f, -5.0f, -5.0f, -5.0f)
                    close()
                    moveTo(11.0f, 15.0f)
                    lineTo(7.0f, 15.0f)
                    curveToRelative(-1.65f, 0.0f, -3.0f, -1.35f, -3.0f, -3.0f)
                    reflectiveCurveToRelative(1.35f, -3.0f, 3.0f, -3.0f)
                    horizontalLineToRelative(4.0f)
                    lineTo(11.0f, 7.0f)
                    lineTo(7.0f, 7.0f)
                    curveToRelative(-2.76f, 0.0f, -5.0f, 2.24f, -5.0f, 5.0f)
                    reflectiveCurveToRelative(2.24f, 5.0f, 5.0f, 5.0f)
                    horizontalLineToRelative(4.0f)
                    verticalLineToRelative(-2.0f)
                    close()
                    moveTo(8.0f, 11.0f)
                    horizontalLineToRelative(8.0f)
                    verticalLineToRelative(2.0f)
                    lineTo(8.0f, 13.0f)
                    close()
                }
            }
            return _outlinedLinkOutlined!!
        }

    private var _filledSync: ImageVector? = null

    val Sync: ImageVector
        get() {
            if (_filledSync != null) {
                return _filledSync!!
            }
            _filledSync = materialIcon(name = "Filled.Sync") {
                materialPath {
                    moveTo(12.0f, 4.0f)
                    lineTo(12.0f, 1.0f)
                    lineTo(8.0f, 5.0f)
                    lineToRelative(4.0f, 4.0f)
                    lineTo(12.0f, 6.0f)
                    curveToRelative(3.31f, 0.0f, 6.0f, 2.69f, 6.0f, 6.0f)
                    curveToRelative(0.0f, 1.01f, -0.25f, 1.97f, -0.7f, 2.8f)
                    lineToRelative(1.46f, 1.46f)
                    curveTo(19.54f, 15.03f, 20.0f, 13.57f, 20.0f, 12.0f)
                    curveToRelative(0.0f, -4.42f, -3.58f, -8.0f, -8.0f, -8.0f)
                    close()
                    moveTo(12.0f, 18.0f)
                    curveToRelative(-3.31f, 0.0f, -6.0f, -2.69f, -6.0f, -6.0f)
                    curveToRelative(0.0f, -1.01f, 0.25f, -1.97f, 0.7f, -2.8f)
                    lineTo(5.24f, 7.74f)
                    curveTo(4.46f, 8.97f, 4.0f, 10.43f, 4.0f, 12.0f)
                    curveToRelative(0.0f, 4.42f, 3.58f, 8.0f, 8.0f, 8.0f)
                    verticalLineToRelative(3.0f)
                    lineToRelative(4.0f, -4.0f)
                    lineToRelative(-4.0f, -4.0f)
                    verticalLineToRelative(3.0f)
                    close()
                }
            }
            return _filledSync!!
        }

    private var _filledKeyFilled: ImageVector? = null

    val KeyFilled: ImageVector
        get() {
            if (_filledKeyFilled != null) {
                return _filledKeyFilled!!
            }
            _filledKeyFilled = materialIcon(name = "Filled.Key") {
                materialPath {
                    moveTo(21.0f, 10.0f)
                    horizontalLineToRelative(-8.35f)
                    curveTo(11.83f, 7.67f, 9.61f, 6.0f, 7.0f, 6.0f)
                    curveToRelative(-3.31f, 0.0f, -6.0f, 2.69f, -6.0f, 6.0f)
                    reflectiveCurveToRelative(2.69f, 6.0f, 6.0f, 6.0f)
                    curveToRelative(2.61f, 0.0f, 4.83f, -1.67f, 5.65f, -4.0f)
                    horizontalLineTo(13.0f)
                    lineToRelative(2.0f, 2.0f)
                    lineToRelative(2.0f, -2.0f)
                    lineToRelative(2.0f, 2.0f)
                    lineToRelative(4.0f, -4.04f)
                    lineTo(21.0f, 10.0f)
                    close()
                    moveTo(7.0f, 15.0f)
                    curveToRelative(-1.65f, 0.0f, -3.0f, -1.35f, -3.0f, -3.0f)
                    curveToRelative(0.0f, -1.65f, 1.35f, -3.0f, 3.0f, -3.0f)
                    reflectiveCurveToRelative(3.0f, 1.35f, 3.0f, 3.0f)
                    curveTo(10.0f, 13.65f, 8.65f, 15.0f, 7.0f, 15.0f)
                    close()
                }
            }
            return _filledKeyFilled!!
        }

    private var _filledFileUpload: ImageVector? = null

    val FileUpload: ImageVector
        get() {
            if (_filledFileUpload != null) {
                return _filledFileUpload!!
            }
            _filledFileUpload = materialIcon(name = "Filled.FileUpload") {
                materialPath {
                    moveTo(9.0f, 16.0f)
                    horizontalLineToRelative(6.0f)
                    verticalLineToRelative(-6.0f)
                    horizontalLineToRelative(4.0f)
                    lineToRelative(-7.0f, -7.0f)
                    lineToRelative(-7.0f, 7.0f)
                    horizontalLineToRelative(4.0f)
                    close()
                    moveTo(5.0f, 18.0f)
                    horizontalLineToRelative(14.0f)
                    verticalLineToRelative(2.0f)
                    lineTo(5.0f, 20.0f)
                    close()
                }
            }
            return _filledFileUpload!!
        }

    private var _filledDataArray: ImageVector? = null

    val DataArray: ImageVector
        get() {
            if (_filledDataArray != null) {
                return _filledDataArray!!
            }
            _filledDataArray = materialIcon(name = "Filled.DataArray") {
                materialPath {
                    moveTo(15.0f, 4.0f)
                    lineToRelative(0.0f, 2.0f)
                    lineToRelative(3.0f, 0.0f)
                    lineToRelative(0.0f, 12.0f)
                    lineToRelative(-3.0f, 0.0f)
                    lineToRelative(0.0f, 2.0f)
                    lineToRelative(5.0f, 0.0f)
                    lineToRelative(0.0f, -16.0f)
                    close()
                }
                materialPath {
                    moveTo(4.0f, 20.0f)
                    lineToRelative(5.0f, 0.0f)
                    lineToRelative(0.0f, -2.0f)
                    lineToRelative(-3.0f, 0.0f)
                    lineToRelative(0.0f, -12.0f)
                    lineToRelative(3.0f, 0.0f)
                    lineToRelative(0.0f, -2.0f)
                    lineToRelative(-5.0f, 0.0f)
                    close()
                }
            }
            return _filledDataArray!!
        }
}
