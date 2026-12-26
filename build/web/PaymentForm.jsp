<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%><%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%><%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<c:set var="title" value="Payment"/>
<c:set var="heading" value="Complete your"/><c:set var="accent" value="payment"/>
<c:set var="subtitle" value="Secure your booking by bank transfer"/>
<c:set var="narrow" value="narrow"/>
<%@include file="_head.jspf"%>
<c:if test="${param['new'] == '1'}"><p class="note ok">Reservation saved. Upload your bank transfer receipt to secure your booking.</p></c:if>
<ul class="rows">
  <li><span>Booking</span><strong>${b.code}</strong></li>
  <li><span>Accommodation</span><strong><c:out value="${b.accName}"/></strong></li>
  <li><span>Check-in</span><strong><fmt:formatDate value="${b.checkIn}" pattern="dd/MM/yyyy"/></strong></li>
  <li><span>Check-out</span><strong><fmt:formatDate value="${b.checkOut}" pattern="dd/MM/yyyy"/></strong></li>
  <li><span>Booking total (stay and BBQ)</span><strong>RM <fmt:formatNumber value="${b.total}" minFractionDigits="2"/></strong></li>
  <c:if test="${b.paidAmount > 0}"><li><span>Already paid</span><strong>RM <fmt:formatNumber value="${b.paidAmount}" minFractionDigits="2"/></strong></li></c:if>
  <li><span>Amount to pay now</span><strong>RM <fmt:formatNumber value="${b.balance}" minFractionDigits="2"/></strong></li>
</ul>
<c:choose>
<c:when test="${b.paymentStatus == 'unpaid' && !b.closed}">
  <p class="note warn">Transfer the amount to pay now to: Bank [BANK NAME], Account [ACCOUNT NO.], Name: Alang Manja Resort. Use your booking code as the payment reference.</p>
  <form method="post" action="${ctx}/payment" enctype="multipart/form-data">
    <input type="hidden" name="id" value="${b.id}">
    <label>Payment receipt (jpg, png or pdf, up to 5 MB) <input type="file" name="receipt" accept=".jpg,.jpeg,.png,.pdf" required></label>
    <button class="btn" type="submit">Submit payment</button>
  </form>
  <p style="text-align:center;margin-top:20px;font-size:14px"><a href="${ctx}/bookings" style="font-weight:700">Pay later (go to My bookings)</a></p>
</c:when>
<c:otherwise>
  <p>Payment status: <strong>${fn:replace(b.paymentStatus, '_', ' ')}</strong>.</p>
  <a class="btn" href="${ctx}/bookings">Go to My bookings</a>
</c:otherwise>
</c:choose>
<%@include file="_foot.jspf"%>
