<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%><%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%><%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<c:set var="title" value="Lost and found"/>
<c:set var="heading" value="Lost &amp;"/><c:set var="accent" value="found"/>
<c:set var="subtitle" value="Report a lost item and track its status"/>
<%@include file="_head.jspf"%>
<div style="max-width:640px;margin:0 auto">
<form method="post" action="${ctx}/lostfound" style="background:#fff;padding:40px;border-radius:24px;box-shadow:var(--shadow-lg);border:1px solid var(--border)">
  <h2 style="font-size:24px;color:var(--green-dark);margin-bottom:20px;text-align:center">Report a lost item</h2>
  <label>Item name <input type="text" name="item" maxlength="100" required></label>
  <label>Description (colour, brand, etc.) <input type="text" name="description" maxlength="255" required></label>
  <jsp:useBean id="now" class="java.util.Date"/>
  <fmt:formatDate value="${now}" pattern="yyyy-MM-dd" var="today"/>
  <label>Date lost <input type="date" name="date" max="${today}" required></label>
  <label>Where was it lost? <input type="text" name="location" maxlength="100" required></label>
  <button class="btn" type="submit">Submit report</button>
</form>
</div>
<h2>My reports</h2>
<c:if test="${empty reports}"><div class="empty"><p>No reports yet.</p></div></c:if>
<c:if test="${not empty reports}"><div class="scroll"><table>
  <tr><th>Item</th><th>Description</th><th>Date lost</th><th>Location</th><th>Status</th></tr>
  <c:forEach var="i" items="${reports}"><tr><td><strong><c:out value="${i.itemName}"/></strong></td><td><c:out value="${i.description}"/></td><td><fmt:formatDate value="${i.dateLost}" pattern="dd/MM/yyyy"/></td><td><c:out value="${i.location}"/></td><td><span class="st pending">${i.status}</span></td></tr></c:forEach>
</table></div></c:if>
<%@include file="_foot.jspf"%>
