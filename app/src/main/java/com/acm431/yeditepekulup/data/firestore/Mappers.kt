package com.acm431.yeditepekulup.data.firestore

import com.acm431.yeditepekulup.data.model.Club
import com.acm431.yeditepekulup.data.model.ClubCategory
import com.acm431.yeditepekulup.data.model.ClubEvent
import com.acm431.yeditepekulup.data.model.ClubMembership
import com.acm431.yeditepekulup.data.model.EventComment
import com.acm431.yeditepekulup.data.model.ParticipationRequest
import com.acm431.yeditepekulup.data.model.RequestStatus
import com.acm431.yeditepekulup.data.model.Suggestion
import com.acm431.yeditepekulup.data.model.UserProfile
import com.acm431.yeditepekulup.data.model.UserRole
import com.google.firebase.firestore.DocumentSnapshot

/*
 * Firestore belgeleri modellere elle eşlenir (toObject/yansıma kullanılmaz).
 * Böylece eksik alanlar güvenli varsayılanlara düşer ve R8/ProGuard kuralı gerekmez.
 */

private fun DocumentSnapshot.millis(field: String): Long =
    getTimestamp(field)?.toDate()?.time ?: System.currentTimeMillis()

fun DocumentSnapshot.toUserProfile(): UserProfile? {
    if (!exists()) return null
    return UserProfile(
        uid = id,
        fullName = getString("fullName").orEmpty(),
        email = getString("email").orEmpty(),
        studentNumber = getString("studentNumber").orEmpty(),
        department = getString("department").orEmpty(),
        role = UserRole.fromKey(getString("role")),
        managedClubId = getString("managedClubId")?.takeIf { it.isNotBlank() }
    )
}

fun DocumentSnapshot.toClub(): Club? {
    if (!exists()) return null
    return Club(
        id = id,
        name = getString("name").orEmpty(),
        nameTr = getString("nameTr").orEmpty(),
        shortName = getString("shortName").orEmpty(),
        descriptionTr = getString("descriptionTr").orEmpty(),
        descriptionEn = getString("descriptionEn").orEmpty(),
        category = ClubCategory.fromKey(getString("category")),
        memberCount = getLong("memberCount") ?: 0L,
        logoUrl = getString("logoUrl").orEmpty()
    )
}

fun DocumentSnapshot.toClubEvent(): ClubEvent? {
    if (!exists()) return null
    return ClubEvent(
        id = id,
        clubId = getString("clubId").orEmpty(),
        clubName = getString("clubName").orEmpty(),
        title = getString("title").orEmpty(),
        description = getString("description").orEmpty(),
        descriptionEn = getString("descriptionEn").orEmpty(),
        date = getString("date").orEmpty(),
        startTime = getString("startTime").orEmpty(),
        endTime = getString("endTime").orEmpty(),
        location = getString("location").orEmpty(),
        capacity = getLong("capacity") ?: 0L,
        approvedCount = getLong("approvedCount") ?: 0L,
        organizers = getString("organizers").orEmpty(),
        seeded = getBoolean("seeded") ?: false
    )
}

fun DocumentSnapshot.toParticipationRequest(): ParticipationRequest? {
    if (!exists()) return null
    return ParticipationRequest(
        id = id,
        eventId = getString("eventId").orEmpty(),
        clubId = getString("clubId").orEmpty(),
        uid = getString("uid").orEmpty(),
        eventTitle = getString("eventTitle").orEmpty(),
        eventDate = getString("eventDate").orEmpty(),
        eventTime = getString("eventTime").orEmpty(),
        studentName = getString("studentName").orEmpty(),
        studentDepartment = getString("studentDepartment").orEmpty(),
        studentEmail = getString("studentEmail").orEmpty(),
        status = RequestStatus.fromKey(getString("status")),
        createdAtMillis = millis("createdAt")
    )
}

fun DocumentSnapshot.toClubMembership(): ClubMembership? {
    if (!exists()) return null
    return ClubMembership(
        id = id,
        clubId = getString("clubId").orEmpty(),
        clubName = getString("clubName").orEmpty(),
        uid = getString("uid").orEmpty(),
        studentName = getString("studentName").orEmpty(),
        studentDepartment = getString("studentDepartment").orEmpty(),
        studentEmail = getString("studentEmail").orEmpty(),
        status = RequestStatus.fromKey(getString("status")),
        createdAtMillis = millis("createdAt")
    )
}

fun DocumentSnapshot.toEventComment(): EventComment? {
    if (!exists()) return null
    return EventComment(
        id = id,
        eventId = getString("eventId").orEmpty(),
        authorUid = getString("authorUid").orEmpty(),
        authorName = getString("authorName").orEmpty(),
        text = getString("text").orEmpty(),
        createdAtMillis = millis("createdAt")
    )
}

fun DocumentSnapshot.toSuggestion(): Suggestion? {
    if (!exists()) return null
    val supporters = (get("supporterUids") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
    return Suggestion(
        id = id,
        clubId = getString("clubId").orEmpty(),
        clubName = getString("clubName").orEmpty(),
        idea = getString("idea").orEmpty(),
        description = getString("description").orEmpty(),
        authorUid = getString("authorUid").orEmpty(),
        authorName = getString("authorName").orEmpty(),
        supporterUids = supporters,
        createdAtMillis = millis("createdAt")
    )
}
