package com.qrn.dashboard.domain.model

enum class XrayClass {
    A, B, C, M, X;

    companion object {
        fun parse(raw: String): XrayClass? {
            val letter = raw.trimStart().firstOrNull()?.uppercaseChar() ?: return null
            return entries.firstOrNull { it.name[0] == letter }
        }
    }
}
