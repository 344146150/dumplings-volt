package com.silviticas.dumplings.ui.detail

import com.silviticas.common.constants.ScannerType

data class QRScannerResult(@ScannerType val type: Int, val scannedText: String?)
