<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%><%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%><%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<c:set var="title" value="Make a reservation"/>
<c:set var="heading" value="Reservation"/><c:set var="accent" value="details"/><c:set var="subtitle" value="${acc.daily ? 'Pick your visit date and guests' : 'Pick your dates and guests'}"/>
<c:set var="narrow" value="narrow"/>
<%@include file="_head.jspf"%>
  <p>Book: <strong><c:out value="${acc.name}"/></strong> - RM <fmt:formatNumber value="${acc.price}" minFractionDigits="2"/> per ${acc.unit}, up to ${acc.capacity} guests.</p>
  <c:if test="${not empty acc.description}"><p class="note warn"><c:out value="${acc.description}"/></p></c:if>
  <form method="post" action="${ctx}/reservation">
    <input type="hidden" name="action" value="check"><input type="hidden" name="accId" value="${acc.id}">
    <label>Customer name <input type="text" value="<c:out value='${customer.name}'/>" readonly></label>
    <label>IC number <input type="text" value="<c:out value='${customer.ic}'/>" readonly></label>
    <label>Phone number <input type="text" value="<c:out value='${customer.phone}'/>" readonly></label>
    <c:choose>
      <c:when test="${acc.daily}">
        <label>Visit date <input type="date" name="checkIn" id="checkIn" min="${today}" value="<c:out value='${param.checkIn}'/>" required></label>
        <label>Last day (only if more than one day) <input type="date" name="lastDay" id="lastDay" min="${today}" value="<c:out value='${param.lastDay}'/>"></label>
      </c:when>
      <c:otherwise>
        <label>Check-in date <input type="date" name="checkIn" id="checkIn" min="${today}" value="<c:out value='${param.checkIn}'/>" required></label>
        <label>Check-out date <input type="date" name="checkOut" id="checkOut" min="${today}" value="<c:out value='${param.checkOut}'/>" required></label>
      </c:otherwise>
    </c:choose>
    <label>Number of guests <input type="number" name="guests" min="1" max="${acc.capacity}" value="<c:out value='${empty param.guests ? 2 : param.guests}'/>" required></label>
    <button class="btn" type="submit">Check availability</button>
  </form>
  <p style="text-align:center;margin-top:20px;font-size:14px"><a href="${ctx}/accommodation" style="font-weight:700">Back to accommodation</a></p>

  <script>
    (function () {
      var inBox = document.getElementById('checkIn');
      var outBox = document.getElementById('checkOut') || document.getElementById('lastDay');
      var daily = outBox.id === 'lastDay';

      /* Overnight: check-out is at least the next day. Day use: last day may equal the first. */
      function updateEndDate() {
        var d = new Date(inBox.value || inBox.min);
        d.setUTCDate(d.getUTCDate() + (daily ? 0 : 1));
        outBox.min = d.toISOString().slice(0, 10);
        if (outBox.value && outBox.value < outBox.min) outBox.value = '';
      }

      inBox.addEventListener('change', updateEndDate);
      updateEndDate();
    })();
  </script>
<%@include file="_foot.jspf"%>
