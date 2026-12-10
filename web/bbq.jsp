<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%><%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%><%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<c:set var="title" value="BBQ booking"/>
<c:set var="heading" value="BBQ"/><c:set var="accent" value="booking"/>
<c:set var="subtitle" value="Add a BBQ night to your confirmed stay"/>
<%@include file="_head.jspf"%>
<div class="duo-wrap" style="max-width:640px;margin:0 auto">
<c:choose>
<c:when test="${empty eligible}"><p class="note bad">You need a confirmed booking to add BBQ. <a href="${ctx}/accommodation">Book now</a></p></c:when>
<c:otherwise>
<form method="post" action="${ctx}/bbq" style="background:#fff;padding:40px;border-radius:24px;box-shadow:var(--shadow-lg);border:1px solid var(--border)">
  <label>Your booking <select name="bookingId"><c:forEach var="b" items="${eligible}"><option value="${b.id}">${b.code} - <c:out value="${b.accName}"/> (${b.checkIn})</option></c:forEach></select></label>
  <label>BBQ package <select name="pkg"><option>Standard</option><option>Premium</option><option>Deluxe</option></select></label>
  <p class="hint">Standard RM30 (4 pax), Premium RM50 (8 pax), Deluxe RM80 (12 pax). Includes grill, charcoal, utensils and a seasoned meat and vegetable set.</p>
  <label>BBQ date <input type="date" name="date" required></label>
  <label>Time <input type="time" name="time" value="18:00" required></label>
  <label>Number of people <input type="number" name="pax" min="1" max="12" value="2" required></label>
  <button class="btn" type="submit">Book BBQ</button>
</form>
</c:otherwise>
</c:choose>
</div>
<c:if test="${not empty bbqList}"><h2>My BBQ bookings</h2><div class="scroll"><table>
  <tr><th>Booking</th><th>Package</th><th>Date</th><th>Time</th><th>People</th><th>Price</th></tr>
  <c:forEach var="q" items="${bbqList}"><tr><td><strong>${q.bookingCode}</strong></td><td>${q.packageType}</td><td>${q.bbqDate}</td><td>${q.bbqTime}</td><td>${q.pax}</td><td>RM <fmt:formatNumber value="${q.price}" minFractionDigits="2"/></td></tr></c:forEach>
</table></div></c:if>
<%@include file="_foot.jspf"%>
