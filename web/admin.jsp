<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%><%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%><%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<c:set var="title" value="Admin dashboard"/>
<%@include file="_head.jspf"%>
<h1>Admin dashboard</h1>
<div class="stats">
  <div><strong>${totalBookings}</strong>Total bookings</div>
  <div><strong>${waiting}</strong>Pending / under review</div>
  <div><strong>${totalUsers}</strong>Registered users</div>
  <div><strong>RM <fmt:formatNumber value="${revenue}" minFractionDigits="2"/></strong>Total revenue</div>
</div>
<h2>Manage bookings</h2>
<c:if test="${empty bookings}"><p>No bookings yet.</p></c:if>
<c:if test="${not empty bookings}"><div class="scroll"><table>
  <tr><th>Code</th><th>Guest</th><th>Accommodation</th><th>Check-in</th><th>Check-out</th><th>Total</th><th>Status</th><th>Payment</th><th>Action</th></tr>
  <c:forEach var="b" items="${bookings}"><tr>
    <td>${b.code}</td><td><c:out value="${b.guestName}"/></td><td><c:out value="${b.accName}"/></td><td>${b.checkIn}</td><td>${b.checkOut}</td>
    <td>RM <fmt:formatNumber value="${b.total}" minFractionDigits="2"/></td>
    <td><span class="st ${b.status}">${fn:replace(b.status, '_', ' ')}</span></td>
    <td><span class="st ${b.paymentStatus}">${fn:replace(b.paymentStatus, '_', ' ')}</span></td>
    <td><div class="inline">
      <c:if test="${not empty b.receipt}"><a class="btn small ghost2" target="_blank" href="${pageContext.request.contextPath}/receipt?id=${b.id}">View receipt</a></c:if>
      <c:if test="${b.status == 'under_review'}"><form class="inline" method="post" action="${pageContext.request.contextPath}/admin"><input type="hidden" name="id" value="${b.id}">
        <button class="btn small" name="decision" value="approve">Approve</button><button class="btn small ghost" name="decision" value="reject">Reject</button></form></c:if>
    </div></td></tr></c:forEach>
</table></div></c:if>
<%@include file="_foot.jspf"%>
