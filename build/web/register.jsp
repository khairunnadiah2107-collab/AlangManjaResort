<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%><%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%><%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<c:set var="title" value="Register"/>
<c:set var="narrow" value="narrow"/>
<%@include file="_head.jspf"%>
<h1>Create an account</h1>
<form method="post" action="${pageContext.request.contextPath}/auth">
  <input type="hidden" name="action" value="register">
  <label>Full name <input type="text" name="name" value="<c:out value='${param.name}'/>" required></label>
  <label>IC number (12 digits, no dashes) <input type="text" name="ic" maxlength="12" value="<c:out value='${param.ic}'/>" required></label>
  <label>Phone number <input type="text" name="phone" maxlength="11" value="<c:out value='${param.phone}'/>" required></label>
  <label>Email <input type="email" name="email" value="<c:out value='${param.email}'/>" required></label>
  <label>Password (6 characters or more) <input type="password" name="password" minlength="6" required></label>
  <button class="btn" type="submit">Register</button>
</form>
<p>Already registered? <a href="${pageContext.request.contextPath}/login.jsp">Log in</a></p>
<%@include file="_foot.jspf"%>
