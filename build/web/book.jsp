<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<!DOCTYPE html>
<html lang="en"><head>
<meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>Book a stay | Alang Manja Resort</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head><body>
<%@include file="_nav.jspf"%>
<main class="narrow">
  <h1>Book a stay</h1>
  <c:if test="${not empty error}"><p class="note bad"><c:out value="${error}"/></p></c:if>
  <form method="post" action="${pageContext.request.contextPath}/booking">
    <label>Accommodation
      <select name="accId" required>
        <c:forEach var="a" items="${accommodations}">
          <option value="${a.id}" ${param.accId == a.id ? 'selected' : ''}>
            <c:out value="${a.name}"/> - RM <fmt:formatNumber value="${a.price}" minFractionDigits="2"/> per night (up to ${a.capacity})
          </option>
        </c:forEach>
      </select>
    </label>
    <label>Check-in <input type="date" name="checkIn" value="<c:out value='${param.checkIn}'/>" required></label>
    <label>Check-out <input type="date" name="checkOut" value="<c:out value='${param.checkOut}'/>" required></label>
    <label>Guests <input type="number" name="guests" min="1" value="<c:out value='${empty param.guests ? 2 : param.guests}'/>" required></label>
    <button class="btn" type="submit">Request booking</button>
  </form>
  <p class="hint">Your request starts as pending until the resort approves it.</p>
</main>
</body></html>
