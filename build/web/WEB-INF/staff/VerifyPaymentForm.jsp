<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%><%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%><%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<c:set var="title" value="Verify payment"/>
<c:set var="heading" value="Verify"/><c:set var="accent" value="payment"/>
<c:set var="subtitle" value="Check each receipt, then approve or reject the payment"/>
<%@include file="/_head.jspf"%>
<div class="toolbar"><div><h2>Waiting for verification</h2><p>Open the receipt first, then decide.</p></div></div>
<c:choose>
<c:when test="${empty waiting}"><div class="empty"><p>No payments are waiting for verification.</p></div></c:when>
<c:otherwise><div class="scroll compact"><table>
  <tr><th>Code</th><th>Guest</th><th>Accommodation</th><th>Dates</th><th>Amount to verify</th><th>Receipt</th><th>Decision</th></tr>
  <c:forEach var="b" items="${waiting}"><tr>
    <td><strong>${b.code}</strong></td>
    <td><c:out value="${b.guestName}"/></td>
    <td><c:out value="${b.accName}"/></td>
    <td class="nw"><fmt:formatDate value="${b.checkIn}" pattern="dd/MM/yyyy"/><span class="muted">to <fmt:formatDate value="${b.checkOut}" pattern="dd/MM/yyyy"/></span></td>
    <td class="nw">RM <fmt:formatNumber value="${b.balance}" minFractionDigits="2"/><c:if test="${b.paidAmount > 0}"><span class="muted">balance (BBQ or changes); total RM <fmt:formatNumber value="${b.total}" minFractionDigits="2"/></span></c:if></td>
    <td><a class="btn small ghost2" target="_blank" href="${ctx}/receipt?id=${b.id}">View receipt</a></td>
    <td><div class="actions">
      <form method="post" action="${ctx}/staff/payments"><input type="hidden" name="id" value="${b.id}"><button class="btn small" name="decision" value="approve" type="submit">Approve</button></form>
      <form method="post" action="${ctx}/staff/payments" onsubmit="return confirm('Reject the payment for ${b.code}?');"><input type="hidden" name="id" value="${b.id}"><button class="btn small ghost" name="decision" value="reject" type="submit">Reject</button></form>
    </div></td>
  </tr></c:forEach>
</table></div></c:otherwise>
</c:choose>

<div class="toolbar mt"><div><h2>Already checked</h2><p>Reservations that have a receipt and were approved or rejected.</p></div></div>
<c:choose>
<c:when test="${empty checked}"><div class="empty"><p>Nothing here yet.</p></div></c:when>
<c:otherwise><div class="scroll compact"><table>
  <tr><th>Code</th><th>Guest</th><th>Accommodation</th><th>Total</th><th>Status</th><th>Payment</th><th>Receipt</th></tr>
  <c:forEach var="b" items="${checked}"><tr>
    <td><strong>${b.code}</strong></td>
    <td><c:out value="${b.guestName}"/></td>
    <td><c:out value="${b.accName}"/></td>
    <td class="nw">RM <fmt:formatNumber value="${b.total}" minFractionDigits="2"/></td>
    <td><span class="st ${b.status}">${fn:replace(b.status, '_', ' ')}</span></td>
    <td><span class="st ${b.paymentStatus}">${fn:replace(b.paymentStatus, '_', ' ')}</span></td>
    <td><a class="btn small ghost2" target="_blank" href="${ctx}/receipt?id=${b.id}">View receipt</a></td>
  </tr></c:forEach>
</table></div></c:otherwise>
</c:choose>
<%@include file="/_foot.jspf"%>
