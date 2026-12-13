package com.acm431.yeditepekulup.ui.president

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.acm431.yeditepekulup.data.model.ClubMembership
import com.acm431.yeditepekulup.data.model.ParticipationRequest
import com.acm431.yeditepekulup.data.model.RequestStatus
import com.acm431.yeditepekulup.data.seed.YeditepeDepartments
import com.acm431.yeditepekulup.i18n.LocalAppLanguage
import com.acm431.yeditepekulup.i18n.strings
import com.acm431.yeditepekulup.ui.components.BadgeKind
import com.acm431.yeditepekulup.ui.components.ClubAvatar
import com.acm431.yeditepekulup.ui.components.PillButtonStyle
import com.acm431.yeditepekulup.ui.components.SmallPillButton
import com.acm431.yeditepekulup.ui.components.StatusBadge
import com.acm431.yeditepekulup.ui.components.YuniCard
import com.acm431.yeditepekulup.ui.components.badgeKind
import com.acm431.yeditepekulup.ui.theme.LocalAppColors
import com.acm431.yeditepekulup.util.DateUtils

/** Başkan ekranlarında bekleyen/işlenmiş bir isteği gösteren ortak satır (hızlı Onayla / Reddet). */
@Composable
fun RequestCard(
    studentName: String,
    subtitle: String,
    meta: String,
    status: RequestStatus,
    busy: Boolean,
    onApprove: () -> Unit,
    onReject: () -> Unit,
    modifier: Modifier = Modifier,
    expired: Boolean = false
) {
    val s = strings()
    val colors = LocalAppColors.current
    YuniCard(modifier = modifier, contentPadding = PaddingValues(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ClubAvatar(initial = studentName.trim().take(1).uppercase(), logoUrl = "", size = 42.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = studentName,
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = meta,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatusBadge(text = s.statusLabel(status), kind = status.badgeKind())
            if (expired) {
                StatusBadge(text = s.expired, kind = BadgeKind.EXPIRED)
            }
            Spacer(modifier = Modifier.weight(1f))
            if (status == RequestStatus.PENDING) {
                SmallPillButton(text = s.reject, onClick = onReject, style = PillButtonStyle.OUTLINED, enabled = !busy)
                SmallPillButton(text = s.approve, onClick = onApprove, style = PillButtonStyle.FILLED, enabled = !busy)
            }
        }
    }
}

@Composable
fun EventRequestCard(
    request: ParticipationRequest,
    busy: Boolean,
    nowMillis: Long,
    onApprove: () -> Unit,
    onReject: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = strings()
    val language = LocalAppLanguage.current
    RequestCard(
        studentName = request.studentName,
        subtitle = "${s.wantsToAttend(request.eventTitle)} · ${DateUtils.formatShort(request.eventDate, request.eventTime, language)}",
        meta = s.studentMeta(YeditepeDepartments.displayName(request.studentDepartment, language), request.studentEmail),
        status = request.status,
        busy = busy,
        onApprove = onApprove,
        onReject = onReject,
        modifier = modifier,
        expired = DateUtils.isEventExpired(request.eventDate, request.eventTime, nowMillis)
    )
}

@Composable
fun MembershipRequestCard(
    membership: ClubMembership,
    busy: Boolean,
    onApprove: () -> Unit,
    onReject: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = strings()
    val language = LocalAppLanguage.current
    RequestCard(
        studentName = membership.studentName,
        subtitle = s.sentClubJoinRequest,
        meta = s.studentMeta(YeditepeDepartments.displayName(membership.studentDepartment, language), membership.studentEmail),
        status = membership.status,
        busy = busy,
        onApprove = onApprove,
        onReject = onReject,
        modifier = modifier
    )
}
