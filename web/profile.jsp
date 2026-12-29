<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%><%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%><%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<c:set var="title" value="My profile"/>
<c:set var="heading" value="Edit"/><c:set var="accent" value="profile"/>
<c:set var="subtitle" value="Keep your contact details up to date"/>
<c:set var="narrow" value="narrow"/>
<%@include file="_head.jspf"%>
<form method="post" action="${ctx}/profile">
  <label>Full name <input type="text" name="name" value="<c:out value='${me.name}'/>" required></label>
  <label>IC number (cannot be changed) <input type="text" value="<c:out value='${me.ic}'/>" readonly></label>
  <label>Phone number <input type="text" name="phone" maxlength="11" value="<c:out value='${me.phone}'/>" required></label>
  <label>Email <input type="email" name="email" value="<c:out value='${me.email}'/>" required></label>
  <button class="btn" type="submit">Update profile</button>
</form>
<%@include file="_foot.jspf"%>
