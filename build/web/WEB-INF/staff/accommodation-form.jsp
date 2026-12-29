<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%><%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%><%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<c:set var="title" value="${empty a ? 'Add accommodation' : 'Edit accommodation'}"/>
<c:set var="heading" value="${empty a ? 'Add' : 'Edit'}"/><c:set var="accent" value="accommodation"/>
<c:set var="subtitle" value="${empty a ? 'Create a new stay for customers to book' : 'Update details, price and availability'}"/>
<c:set var="narrow" value="narrow"/>
<%@include file="/_head.jspf"%>
<c:set var="posted" value="${pageContext.request.method == 'POST'}"/>
<form method="post" action="${ctx}/staff/accommodations/edit">
  <input type="hidden" name="id" value="${empty a ? 0 : a.id}">
  <label>Type <input type="text" name="type" autocomplete="off" maxlength="50" value="<c:out value='${posted ? param.type : a.type}'/>" required></label>
  <label>Name <input type="text" name="name" maxlength="100" value="<c:out value='${posted ? param.name : a.name}'/>" required></label>
  <label>Description <input type="text" name="description" maxlength="255" value="<c:out value='${posted ? param.description : a.description}'/>"></label>
  <label>Facilities (separate with commas) <input type="text" name="facilities" maxlength="255" value="<c:out value='${posted ? param.facilities : a.facilities}'/>"></label>
  <c:set var="pt" value="${posted ? param.pricingType : a.pricingType}"/>
  <label>Pricing <select name="pricingType">
    <option value="NIGHTLY" ${pt != 'DAILY' ? 'selected' : ''}>Per night (overnight stay)</option>
    <option value="DAILY" ${pt == 'DAILY' ? 'selected' : ''}>Per day (day use)</option>
  </select></label>
  <label>Price (RM) <input type="number" name="price" min="1" step="0.01" value="<c:out value='${posted ? param.price : a.price}'/>" required></label>
  <label>Minimum guests (shown to customers only) <input type="number" name="minCapacity" min="1" value="<c:out value='${posted ? param.minCapacity : (empty a ? 1 : a.minCapacity)}'/>"></label>
  <label>Maximum guests <input type="number" name="capacity" min="1" value="<c:out value='${posted ? param.capacity : a.capacity}'/>" required></label>
  <input type="hidden" name="image" value="<c:out value='${posted ? param.image : a.image}'/>">
  <label class="check"><input type="checkbox" name="available" value="on" ${(posted ? param.available == 'on' : (empty a ? true : a.available)) ? 'checked' : ''}> Available for booking</label>
  <button class="btn" type="submit">${empty a ? 'Add accommodation' : 'Save changes'}</button>
  <a class="btn ghost2" href="${ctx}/staff/accommodations">Cancel</a>
</form>
<%@include file="/_foot.jspf"%>
