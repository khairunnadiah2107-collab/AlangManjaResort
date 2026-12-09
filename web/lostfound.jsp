<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%><%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%><%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<c:set var="title" value="Lost and found"/>
<%@include file="_head.jspf"%>
<h1>Lost &amp; found</h1>
<h2>Report a lost item</h2>
<form method="post" action="${pageContext.request.contextPath}/lostfound" class="narrow-form">
  <label>Item name <input type="text" name="item" maxlength="100" required></label>
  <label>Description (colour, brand, etc.) <input type="text" name="description" maxlength="255" required></label>
  <label>Date lost <input type="date" name="date" required></label>
  <label>Where was it lost? <input type="text" name="location" maxlength="100" required></label>
  <button class="btn" type="submit">Submit report</button>
</form>
<h2>My reports</h2>
<c:if test="${empty reports}"><p>No reports yet.</p></c:if>
<c:if test="${not empty reports}"><div class="scroll"><table>
  <tr><th>Item</th><th>Description</th><th>Date lost</th><th>Location</th><th>Status</th></tr>
  <c:forEach var="i" items="${reports}"><tr><td><c:out value="${i.itemName}"/></td><td><c:out value="${i.description}"/></td><td>${i.dateLost}</td><td><c:out value="${i.location}"/></td><td><span class="st pending">${i.status}</span></td></tr></c:forEach>
</table></div></c:if>
<%@include file="_foot.jspf"%>
