<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%><%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%><%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<c:set var="title" value="Manage lost and found reports"/>
<c:set var="heading" value="Lost &amp;"/><c:set var="accent" value="found reports"/>
<c:set var="subtitle" value="Review what guests reported and update the status"/>
<%@include file="/_head.jspf"%>
<c:choose>
<c:when test="${empty reports}"><div class="empty"><p>No lost and found reports yet.</p></div></c:when>
<c:otherwise><div class="scroll compact"><table>
  <tr><th>Item</th><th>Reported by</th><th>Date lost</th><th>Where</th><th>Status</th><th>Update status</th></tr>
  <c:forEach var="i" items="${reports}"><tr>
    <td class="wrap"><strong><c:out value="${i.itemName}"/></strong><span class="muted"><c:out value="${i.description}"/></span></td>
    <td><c:out value="${i.reporterName}"/><span class="muted"><c:out value="${i.reporterPhone}"/></span></td>
    <td class="nw"><fmt:formatDate value="${i.dateLost}" pattern="dd/MM/yyyy"/></td>
    <td class="wrap"><c:out value="${i.location}"/></td>
    <td><span class="st ${i.status}">${i.status}</span></td>
    <td><form class="inline" method="post" action="${ctx}/staff/lostfound">
      <input type="hidden" name="id" value="${i.id}">
      <select name="status" aria-label="New status">
        <option value="pending" ${i.status == 'pending' ? 'selected' : ''}>Pending</option>
        <option value="found" ${i.status == 'found' ? 'selected' : ''}>Found</option>
        <option value="returned" ${i.status == 'returned' ? 'selected' : ''}>Returned</option>
        <option value="closed" ${i.status == 'closed' ? 'selected' : ''}>Closed</option>
      </select>
      <button class="btn small" type="submit">Update</button>
    </form></td>
  </tr></c:forEach>
</table></div></c:otherwise>
</c:choose>
<%@include file="/_foot.jspf"%>
