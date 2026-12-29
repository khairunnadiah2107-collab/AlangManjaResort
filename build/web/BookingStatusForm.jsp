<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%><%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%><%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<c:set var="title" value="My bookings"/>
<c:set var="heading" value="My"/><c:set var="accent" value="bookings"/>
<c:set var="subtitle" value="Track your reservations, payments and reviews"/>
<%@include file="_head.jspf"%>
<c:if test="${param.bbq == 'added'}"><p class="note ok">BBQ booked. The price was added to your stay total.</p></c:if>
<c:if test="${param.paid == '1'}"><p class="note ok">Payment submitted. Your booking is under review.</p></c:if>
<c:if test="${param.reviewed == '1'}"><p class="note ok">Thank you for your review!</p></c:if>
<c:choose>
<c:when test="${empty bookings}"><div class="empty"><p>You have no bookings yet.</p><a class="btn" href="${ctx}/accommodation">Make a reservation</a></div></c:when>
<c:otherwise><div class="scroll"><table>
  <tr><th>Booking</th><th>Accommodation</th><th>Check-in / first day</th><th>Check-out / last day</th><th>Total</th><th>Status</th><th>Payment</th><th>Action</th></tr>
  <c:forEach var="b" items="${bookings}"><tr>
    <td><strong>${b.code}</strong></td><td><c:out value="${b.accName}"/><c:forEach var="q" items="${bbqList}"><c:if test="${q.bookingCode == b.code}"><span class="muted" style="display:block">BBQ ${q.packageType}: ${q.bbqDate} ${q.bbqTime}, ${q.pax} pax, RM <fmt:formatNumber value="${q.price}" minFractionDigits="2"/></span></c:if></c:forEach></td><td>${b.checkIn}</td><td>${b.lastDay}<c:if test="${b.daily}"><span class="muted">Day use</span></c:if></td>
    <td>RM <fmt:formatNumber value="${b.total}" minFractionDigits="2"/><c:if test="${b.paidAmount > 0 && b.balance > 0}"><span class="muted">Balance to pay: RM <fmt:formatNumber value="${b.balance}" minFractionDigits="2"/></span></c:if></td>
    <td><span class="st ${b.status}">${fn:replace(b.status, '_', ' ')}</span></td>
    <td><span class="st ${b.paymentStatus}">${fn:replace(b.paymentStatus, '_', ' ')}</span></td>
    <td><c:if test="${b.paymentStatus == 'unpaid' && !b.closed}"><a class="btn small" href="${ctx}/payment?id=${b.id}">Pay now</a></c:if>
        <c:if test="${b.status == 'confirmed' && b.paymentStatus == 'paid' && b.accName != 'BBQ only'}"><a class="btn small" href="${ctx}/review?booking=${b.id}">Review</a></c:if></td>
  </tr></c:forEach>
</table></div></c:otherwise>
</c:choose>
<%@include file="_foot.jspf"%>
