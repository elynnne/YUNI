package com.acm431.yeditepekulup.util

/** Form alanlarında gösterilen doğrulama hataları (metinleri AppStrings.fieldError). */
enum class FieldError {
    NAME_REQUIRED,
    NAME_TWO_WORDS,
    STUDENT_NUMBER,
    DEPARTMENT_REQUIRED,
    EMAIL_REQUIRED,
    EMAIL_DOMAIN,
    PASSWORD_REQUIRED,
    PASSWORD_LENGTH,
    CLUB_REQUIRED,
    TITLE,
    DESCRIPTION_REQUIRED,
    DATE_REQUIRED,
    TIME_REQUIRED,
    PAST_DATETIME,
    LOCATION_REQUIRED,
    CAPACITY_INVALID,
    CAPACITY_BELOW_APPROVED,
    TOPIC_REQUIRED,
    IDEA_REQUIRED,
    DESCRIPTION_TOO_LONG,
    COMMENT_EMPTY,
    COMMENT_TOO_LONG,
    PASSWORD_MISMATCH,
    PASSWORD_SAME_AS_OLD,
    WRONG_CURRENT_PASSWORD
}

object Validators {
    const val SCHOOL_DOMAIN = "@std.yeditepe.edu.tr"
    const val MIN_PASSWORD_LENGTH = 6
    const val MAX_COMMENT_LENGTH = 500
    const val MAX_DESCRIPTION_LENGTH = 500
    const val MAX_CAPACITY = 5000L

    private val schoolEmailRegex = Regex("^[a-z0-9._%+-]+@std\\.yeditepe\\.edu\\.tr$")
    private val studentNumberRegex = Regex("^\\d{11}$")

    fun normalizeEmail(email: String): String = email.trim().lowercase()

    fun normalizeName(name: String): String =
        name.trim().split(Regex("\\s+")).filter { it.isNotBlank() }.joinToString(" ")

    fun isSchoolEmail(email: String): Boolean = schoolEmailRegex.matches(normalizeEmail(email))

    fun isValidFullName(name: String): Boolean =
        name.trim().split(Regex("\\s+")).count { it.isNotBlank() } >= 2

    fun isValidStudentNumber(number: String): Boolean = studentNumberRegex.matches(number.trim())

    fun isValidPassword(password: String): Boolean = password.length >= MIN_PASSWORD_LENGTH

    fun emailError(email: String): FieldError? = when {
        email.isBlank() -> FieldError.EMAIL_REQUIRED
        !isSchoolEmail(email) -> FieldError.EMAIL_DOMAIN
        else -> null
    }

    fun passwordError(password: String, checkLength: Boolean): FieldError? = when {
        password.isEmpty() -> FieldError.PASSWORD_REQUIRED
        checkLength && !isValidPassword(password) -> FieldError.PASSWORD_LENGTH
        else -> null
    }

    fun fullNameError(name: String): FieldError? = when {
        name.isBlank() -> FieldError.NAME_REQUIRED
        !isValidFullName(name) -> FieldError.NAME_TWO_WORDS
        else -> null
    }

    fun studentNumberError(number: String): FieldError? =
        if (isValidStudentNumber(number)) null else FieldError.STUDENT_NUMBER

    fun commentError(text: String): FieldError? {
        val trimmed = text.trim()
        return when {
            trimmed.isEmpty() -> FieldError.COMMENT_EMPTY
            trimmed.length > MAX_COMMENT_LENGTH -> FieldError.COMMENT_TOO_LONG
            else -> null
        }
    }
}
