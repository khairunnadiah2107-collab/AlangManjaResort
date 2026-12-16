<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%><%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%><%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<c:set var="title" value="Register"/>
<c:set var="heading" value="Create"/><c:set var="accent" value="account"/>
<c:set var="subtitle" value="Join us and start your nature adventure"/>
<c:set var="narrow" value="duo"/>
<%@include file="_head.jspf"%>
<div class="two">
  <form method="post" action="${ctx}/auth">
    <h2>Customer registration</h2>
    <input type="hidden" name="action" value="register">
    <label>Full name <input type="text" name="name" value="<c:out value='${param.name}'/>" required></label>
    <label>IC number (12 digits, no dashes) <input type="text" name="ic" maxlength="12" value="<c:out value='${param.ic}'/>" required></label>
    <label>Email <input type="email" name="email" value="<c:out value='${param.email}'/>" required></label>
    <label>Phone number <input type="text" name="phone" maxlength="11" value="<c:out value='${param.phone}'/>" required></label>
    <label>Password (6 characters or more) <input type="password" name="password" minlength="6" required></label>
    <button class="btn" type="submit">Register as customer</button>
    <p>Already registered? <a href="${ctx}/login.jsp">Log in</a></p>
  </form>
  <form method="post" action="${ctx}/auth">
    <h2>Staff registration</h2>
    <c:if test="${not empty staffError}"><p class="note bad"><c:out value="${staffError}"/></p></c:if>
    <input type="hidden" name="action" value="registerStaff">
    <label>Full name <input type="text" name="staffName" value="<c:out value='${param.staffName}'/>" required></label>
    <label>IC number (12 digits, no dashes) <input type="text" name="staffIc" maxlength="12" value="<c:out value='${param.staffIc}'/>" required></label>
    <label>Email <input type="email" name="staffEmail" value="<c:out value='${param.staffEmail}'/>" required></label>
    <label>Phone number <input type="text" name="staffPhone" maxlength="11" value="<c:out value='${param.staffPhone}'/>" required></label>
    <label>Password (6 characters or more) <input type="password" name="staffPassword" minlength="6" required></label>
    <button class="btn" type="submit">Register as staff</button>
    <p>Already registered? <a href="${ctx}/login.jsp">Log in</a></p>
  </form>
</div>
<%@include file="_foot.jspf"%>
