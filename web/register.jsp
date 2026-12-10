<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%><%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%><%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<c:set var="title" value="Register"/>
<c:set var="heading" value="Create"/><c:set var="accent" value="account"/>
<c:set var="subtitle" value="Join us and start your nature adventure"/>
<c:set var="narrow" value="narrow"/>
<%@include file="_head.jspf"%>
<form method="post" action="${ctx}/auth">
  <input type="hidden" name="action" value="register">
  <label>Full name <input type="text" name="name" value="<c:out value='${param.name}'/>" required></label>
  <label>IC number (12 digits, no dashes) <input type="text" name="ic" maxlength="12" value="<c:out value='${param.ic}'/>" required></label>
  <label>Phone number <input type="text" name="phone" maxlength="11" value="<c:out value='${param.phone}'/>" required></label>
  <label>Email <input type="email" name="email" value="<c:out value='${param.email}'/>" required></label>
  <label>Password (6 characters or more) <input type="password" name="password" minlength="6" required></label>
  <button class="btn" type="submit">Register</button>
</form>
<p style="text-align:center;margin-top:22px;font-size:14px">Already registered? <a href="${ctx}/login.jsp" style="font-weight:700">Log in</a></p>
<%@include file="_foot.jspf"%>
