<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%><%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%><%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<c:set var="title" value="${empty p ? 'Add promotion' : 'Edit promotion'}"/>
<c:set var="heading" value="${empty p ? 'Add' : 'Edit'}"/><c:set var="accent" value="promotion"/>
<c:set var="subtitle" value="${empty p ? 'Create a new offer for customers' : 'Update the offer'}"/>
<c:set var="narrow" value="narrow"/>
<%@include file="/_head.jspf"%>
<c:set var="posted" value="${pageContext.request.method == 'POST'}"/>
<form method="post" action="${ctx}/staff/promotions/edit">
  <input type="hidden" name="id" value="${empty p ? 0 : p.id}">
  <label>Title <input type="text" name="title" maxlength="100" value="<c:out value='${posted ? param.title : p.title}'/>" required></label>
  <label>Description <input type="text" name="description" maxlength="255" value="<c:out value='${posted ? param.description : p.description}'/>"></label>
  <label>Discount (%) <input type="number" name="discount" min="1" max="100" value="<c:out value='${posted ? param.discount : p.discount}'/>" required></label>
  <label>Valid until (leave empty for no end date) <input type="date" name="validUntil" value="<c:out value='${posted ? param.validUntil : p.validUntil}'/>"></label>
  <label class="check"><input type="checkbox" name="active" value="on" ${(posted ? param.active == 'on' : (empty p ? true : p.active)) ? 'checked' : ''}> Active (visible to customers)</label>
  <button class="btn" type="submit">${empty p ? 'Add promotion' : 'Save changes'}</button>
  <a class="btn ghost2" href="${ctx}/staff/promotions">Cancel</a>
</form>
<%@include file="/_foot.jspf"%>
