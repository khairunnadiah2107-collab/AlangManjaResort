<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%><%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%><%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<c:set var="title" value="Admin dashboard"/>
<c:set var="heading" value="Admin"/><c:set var="accent" value="dashboard"/>
<c:set var="subtitle" value="Manage Alang Manja Resort operations"/>
<%@include file="_head.jspf"%>
<div class="stats-row">
  <div class="stat-card"><h3>${totalBookings}</h3><p>Total bookings</p></div>
  <div class="stat-card"><h3 style="color:var(--warn)">${waiting}</h3><p>Pending / under review</p></div>
  <div class="stat-card"><h3>${totalUsers}</h3><p>Registered users</p></div>
  <div class="stat-card"><h3 style="color:var(--green-mid)">RM <fmt:formatNumber value="${revenue}" minFractionDigits="2"/></h3><p>Total revenue</p></div>
</div>
<h2>Manage bookings</h2>
<c:if test="${empty bookings}"><div class="empty"><p>No bookings yet.</p></div></c:if>
<c:if test="${not empty bookings}"><div class="scroll"><table>
  <tr><th>Code</th><th>Guest</th><th>Accommodation</th><th>Check-in</th><th>Check-out</th><th>Total</th><th>Status</th><th>Payment</th><th>Action</th></tr>
  <c:forEach var="b" items="${bookings}"><tr>
    <td><strong>${b.code}</strong></td><td><c:out value="${b.guestName}"/></td><td><c:out value="${b.accName}"/></td><td>${b.checkIn}</td><td>${b.checkOut}</td>
    <td>RM <fmt:formatNumber value="${b.total}" minFractionDigits="2"/></td>
    <td><span class="st ${b.status}">${fn:replace(b.status, '_', ' ')}</span></td>
    <td><span class="st ${b.paymentStatus}">${fn:replace(b.paymentStatus, '_', ' ')}</span></td>
    <td><div class="inline">
      <c:if test="${not empty b.receipt}"><a class="btn small ghost2" target="_blank" href="${ctx}/receipt?id=${b.id}">View receipt</a></c:if>
      <c:if test="${b.status == 'under_review'}"><form class="inline" method="post" action="${ctx}/admin"><input type="hidden" name="id" value="${b.id}">
        <button class="btn small" name="decision" value="approve">Approve</button><button class="btn small ghost" name="decision" value="reject">Reject</button></form></c:if>
      <form class="inline" method="post" action="${ctx}/admin" onsubmit="return confirm('Delete booking ${b.code} permanently? This also deletes its receipt picture and cannot be undone.');"><input type="hidden" name="id" value="${b.id}">
        <button class="btn small ghost" name="decision" value="delete">Delete</button></form>
    </div></td></tr></c:forEach>
</table></div></c:if>
<%@include file="_foot.jspf"%>
