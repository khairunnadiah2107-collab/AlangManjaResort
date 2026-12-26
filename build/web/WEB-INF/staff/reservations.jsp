<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%><%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%><%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<c:set var="title" value="Manage reservations"/>
<c:set var="heading" value="Manage"/><c:set var="accent" value="reservations"/>
<c:set var="subtitle" value="View, edit or delete customer reservations"/>
<%@include file="/_head.jspf"%>
<c:choose>
<c:when test="${empty bookings}"><div class="empty"><p>No reservations yet.</p></div></c:when>
<c:otherwise><div class="scroll compact"><table>
  <tr><th>Code</th><th>Guest</th><th>Accommodation</th><th>Dates</th><th>Total</th><th>Status</th><th>Payment</th><th>Action</th></tr>
  <c:forEach var="b" items="${bookings}"><tr>
    <td class="nw"><strong>${b.code}</strong></td>
    <td><c:out value="${b.guestName}"/><span class="muted">${b.guests} guest${b.guests > 1 ? 's' : ''}</span></td>
    <td><c:out value="${b.accName}"/></td>
    <td class="nw"><fmt:formatDate value="${b.checkIn}" pattern="dd/MM/yyyy"/><span class="muted">to <fmt:formatDate value="${b.checkOut}" pattern="dd/MM/yyyy"/></span></td>
    <td class="nw">RM <fmt:formatNumber value="${b.total}" minFractionDigits="2"/></td>
    <td><span class="st ${b.status}">${fn:replace(b.status, '_', ' ')}</span></td>
    <td><span class="st ${b.paymentStatus}">${fn:replace(b.paymentStatus, '_', ' ')}</span></td>
    <td><div class="actions">
      <c:if test="${b.accName != 'BBQ only' && (b.status == 'pending' || b.status == 'under_review' || b.status == 'confirmed')}"><a class="btn small" href="${ctx}/staff/reservations/edit?id=${b.id}">Edit</a></c:if>
      <form method="post" action="${ctx}/staff/reservations" onsubmit="return confirm('Delete reservation ${b.code} permanently? This also deletes its receipt picture, reviews and BBQ orders, and cannot be undone.');">
        <input type="hidden" name="id" value="${b.id}">
        <button class="btn small ghost" type="submit">Delete</button>
      </form>
    </div></td>
  </tr></c:forEach>
</table></div></c:otherwise>
</c:choose>
<%@include file="/_foot.jspf"%>
