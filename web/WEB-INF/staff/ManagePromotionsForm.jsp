<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%><%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%><%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<c:set var="title" value="Manage promotions"/>
<c:set var="heading" value="Manage"/><c:set var="accent" value="promotions"/>
<c:set var="subtitle" value="Create and control the offers customers see"/>
<%@include file="/_head.jspf"%>
<div class="toolbar"><div><h2>Promotions</h2><p>Only active promotions that have not expired are shown to customers.</p></div><a class="btn small" href="${ctx}/staff/promotions/edit">Add promotion</a></div>
<c:choose>
<c:when test="${empty promotions}"><div class="empty"><p>No promotions yet.</p></div></c:when>
<c:otherwise><div class="scroll compact"><table>
  <tr><th>Title</th><th>Discount</th><th>Valid until</th><th>Status</th><th>Action</th></tr>
  <c:forEach var="p" items="${promotions}"><tr>
    <td class="wrap"><strong><c:out value="${p.title}"/></strong><span class="muted"><c:out value="${p.description}"/></span></td>
    <td>${p.discount}% off</td>
    <td class="nw"><c:choose><c:when test="${empty p.validUntil}">No end date</c:when><c:otherwise><fmt:formatDate value="${p.validUntil}" pattern="dd/MM/yyyy"/></c:otherwise></c:choose></td>
    <td><span class="st ${p.active ? 'active' : 'off'}">${p.active ? 'Active' : 'Off'}</span></td>
    <td><div class="actions">
      <a class="btn small" href="${ctx}/staff/promotions/edit?id=${p.id}">Edit</a>
      <form method="post" action="${ctx}/staff/promotions"><input type="hidden" name="id" value="${p.id}"><input type="hidden" name="action" value="${p.active ? 'off' : 'on'}">
        <button class="btn small ${p.active ? 'ghost2' : ''}" type="submit">${p.active ? 'Switch off' : 'Switch on'}</button></form>
      <form method="post" action="${ctx}/staff/promotions" onsubmit="return confirm('Delete this promotion permanently?');"><input type="hidden" name="id" value="${p.id}"><input type="hidden" name="action" value="delete">
        <button class="btn small ghost" type="submit">Delete</button></form>
    </div></td>
  </tr></c:forEach>
</table></div></c:otherwise>
</c:choose>
<%@include file="/_foot.jspf"%>
