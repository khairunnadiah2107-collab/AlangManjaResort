<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%><%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%><%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<c:set var="title" value="Make a reservation"/>
<c:set var="heading" value="Confirm your"/><c:set var="accent" value="reservation"/><c:set var="subtitle" value="Please review the details below before confirming."/>
<c:set var="narrow" value="narrow"/>
<%@include file="_head.jspf"%>
  <ul class="rows">
    <li><span>Guest name</span><strong><c:out value="${customer.name}"/></strong></li>
    <li><span>Accommodation</span><strong><c:out value="${r.accName}"/></strong></li>
    <li><span>Check-in</span><strong><fmt:formatDate value="${r.checkIn}" pattern="dd/MM/yyyy"/></strong></li>
    <li><span>Check-out</span><strong><fmt:formatDate value="${r.checkOut}" pattern="dd/MM/yyyy"/></strong></li>
    <li><span>Guests</span><strong>${r.guests}</strong></li>
    <li><span>Availability</span><strong class="okc">${r.availability}</strong></li>
    <li><span>Subtotal (${r.nights} night${r.nights > 1 ? 's' : ''})</span><strong>RM <fmt:formatNumber value="${r.subtotal}" minFractionDigits="2"/></strong></li>
    <c:if test="${r.discount > 0}"><li><span><c:out value="${r.promoTitle}"/> (${r.discount}% off)</span><strong>- RM <fmt:formatNumber value="${r.discountAmount}" minFractionDigits="2" maxFractionDigits="2"/></strong></li></c:if>
    <li><span>Total</span><strong>RM <fmt:formatNumber value="${r.total}" minFractionDigits="2"/></strong></li>
  </ul>
  <%@include file="VerifyConfirmReservationForm.jsp"%>
<%@include file="_foot.jspf"%>