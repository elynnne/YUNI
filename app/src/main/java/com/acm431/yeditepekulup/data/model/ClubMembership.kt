package com.acm431.yeditepekulup.data.model

/** Firestore `club_memberships/{clubId}_{uid}` belgesi (kulüp üyelik isteği). */
data class ClubMembership(
    val id: String,
    val clubId: String,
    val clubName: String,
    val uid: String,
    val studentName: String,
    val studentDepartment: String,
    val studentEmail: String,
    val status: RequestStatus,
    val createdAtMillis: Long
) {
    companion object {
        fun documentId(clubId: String, uid: String): String = "${clubId}_$uid"
    }
}
