<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%><%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%><%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<c:set var="title" value="Manage accommodations availability"/>
<c:set var="heading" value="Manage"/><c:set var="accent" value="accommodations"/>
<c:set var="subtitle" value="Switch stays on or off and keep prices up to date"/>
<%@include file="/_head.jspf"%>
<div class="toolbar"><div><h2>Accommodations</h2><p>Unavailable stays are hidden from customers and cannot be booked.</p></div><a class="btn small" href="${ctx}/staff/accommodations/edit">Add accommodation</a></div>
<c:choose>
<c:when test="${empty accommodations}"><div class="empty"><p>No accommodations yet.</p></div></c:when>
<c:otherwise><div class="scroll compact"><table>
  <tr><th>Name</th><th>Type</th><th>Price</th><th>Capacity</th><th>Availability</th><th>Action</th></tr>
  <c:forEach var="a" items="${accommodations}"><tr>
    <td><strong><c:out value="${a.name}"/></strong><span class="muted"><c:out value="${a.description}"/></span><c:if test="${not empty a.facilities}"><span class="muted">Facilities: <c:out value="${a.facilities}"/></span></c:if></td>
    <td><c:out value="${a.type}"/></td>
    <td class="nw">RM <fmt:formatNumber value="${a.price}" minFractionDigits="2"/><span class="muted">per ${a.unit}</span></td>
    <td>${a.capacityLabel} guests</td>
    <td><span class="st ${a.available ? 'available' : 'unavailable'}">${a.available ? 'Available' : 'Unavailable'}</span></td>
    <td><div class="actions">
      <a class="btn small" href="${ctx}/staff/accommodations/edit?id=${a.id}">Edit</a>
      <form method="post" action="${ctx}/staff/accommodations"><input type="hidden" name="id" value="${a.id}"><input type="hidden" name="state" value="${a.available ? 'off' : 'on'}">
        <button class="btn small ${a.available ? 'ghost' : 'ghost2'}" type="submit">${a.available ? 'Switch off' : 'Switch on'}</button></form>
    </div></td>
  </tr></c:forEach>
</table></div></c:otherwise>
</c:choose>
<%@include file="/_foot.jspf"%>
