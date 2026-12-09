<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%><%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%><%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<c:set var="title" value="Make a reservation"/>
<c:set var="narrow" value="narrow"/>
<%@include file="_head.jspf"%>
<c:choose>
<c:when test="${empty r}">
  <h1>Reservation details</h1>
  <p>Book: <strong><c:out value="${acc.name}"/></strong> - RM <fmt:formatNumber value="${acc.price}" minFractionDigits="2"/> per night, up to ${acc.capacity} guests.</p>
  <form method="post" action="${pageContext.request.contextPath}/reservation">
    <input type="hidden" name="action" value="check"><input type="hidden" name="accId" value="${acc.id}">
    <label>Customer name <input type="text" value="<c:out value='${customer.name}'/>" readonly></label>
    <label>IC number <input type="text" value="<c:out value='${customer.ic}'/>" readonly></label>
    <label>Phone number <input type="text" value="<c:out value='${customer.phone}'/>" readonly></label>
    <label>Check-in date <input type="date" name="checkIn" value="<c:out value='${param.checkIn}'/>" required></label>
    <label>Check-out date <input type="date" name="checkOut" value="<c:out value='${param.checkOut}'/>" required></label>
    <label>Number of guests <input type="number" name="guests" min="1" max="${acc.capacity}" value="<c:out value='${empty param.guests ? 2 : param.guests}'/>" required></label>
    <button class="btn" type="submit">Check availability</button>
  </form>
  <p><a href="${pageContext.request.contextPath}/accommodation">Back to accommodation</a></p>
</c:when>
<c:otherwise>
  <h1>Confirm your reservation</h1>
  <p>Please review the details below before confirming.</p>
  <ul class="rows">
    <li><span>Guest name</span><strong><c:out value="${customer.name}"/></strong></li>
    <li><span>Accommodation</span><strong><c:out value="${r.accName}"/></strong></li>
    <li><span>Check-in</span><strong>${r.checkIn}</strong></li>
    <li><span>Check-out</span><strong>${r.checkOut}</strong></li>
    <li><span>Guests</span><strong>${r.guests}</strong></li>
    <li><span>Availability</span><strong class="okc">${r.availability}</strong></li>
    <li><span>Subtotal (${r.nights} night${r.nights > 1 ? 's' : ''})</span><strong>RM <fmt:formatNumber value="${r.subtotal}" minFractionDigits="2"/></strong></li>
    <li><span>Total</span><strong>RM <fmt:formatNumber value="${r.total}" minFractionDigits="2"/></strong></li>
  </ul>
  <form method="post" action="${pageContext.request.contextPath}/reservation" onsubmit="return confirm('Please confirm that all reservation details are correct.');">
    <input type="hidden" name="action" value="confirm">
    <button class="btn" type="submit">Confirm reservation</button>
    <a class="btn ghost" href="${pageContext.request.contextPath}/reservation?acc=${r.accId}">Review again</a>
  </form>
</c:otherwise>
</c:choose>
<%@include file="_foot.jspf"%>
