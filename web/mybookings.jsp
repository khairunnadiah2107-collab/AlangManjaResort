<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<!DOCTYPE html>
<html lang="en"><head>
<meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>My bookings | Alang Manja Resort</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head><body>
<%@include file="_nav.jspf"%>
<main>
  <h1>My bookings</h1>
  <c:if test="${param.placed == '1'}"><p class="note ok">Request sent. We will approve or reject it soon.</p></c:if>
  <c:choose>
    <c:when test="${empty bookings}">
      <p>No bookings yet. <a href="${pageContext.request.contextPath}/booking?action=new">Book your first stay.</a></p>
    </c:when>
    <c:otherwise>
      <div class="scroll"><table>
        <tr><th>Stay</th><th>Check-in</th><th>Check-out</th><th>Guests</th><th>Total</th><th>Status</th></tr>
        <c:forEach var="b" items="${bookings}">
          <tr>
            <td><c:out value="${b.accName}"/></td><td>${b.checkIn}</td><td>${b.checkOut}</td><td>${b.guests}</td>
            <td>RM <fmt:formatNumber value="${b.total}" minFractionDigits="2"/></td>
            <td><span class="st ${b.status}">${b.status}</span></td>
          </tr>
        </c:forEach>
      </table></div>
    </c:otherwise>
  </c:choose>
</main>
</body></html>
