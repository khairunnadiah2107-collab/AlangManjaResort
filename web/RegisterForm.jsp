<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%><%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%><%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<c:set var="title" value="Register"/>
<c:set var="heading" value="Create"/><c:set var="accent" value="account"/>
<c:set var="subtitle" value="Join us and start your nature adventure"/>
<c:set var="narrow" value="duo"/>
<%@include file="_head.jspf"%>
<jsp:useBean id="staffDA" class="com.alangmanja.dao.StaffDA"/>

<%-- one form (guest, or staff adding staff) sits centred; two sit side by side --%>
<style>.two>form:only-of-type{grid-column:1/-1;width:100%;max-width:520px;margin:0 auto}</style>

<div class="two">

  <c:if test="${!sessionScope.user.staff}">
  <form method="post" action="${ctx}/register">
    <h2>Customer registration</h2>
    <input type="hidden" name="action" value="register">
    <h3 class="form-section">Personal details</h3>
    <label>Full name <input type="text" name="name" value="<c:out value='${param.name}'/>" required></label>
    <label>IC number (12 digits, no dashes) <input type="text" name="ic" maxlength="12" value="<c:out value='${param.ic}'/>" required></label>
    <h3 class="form-section">Contact and sign-in</h3>
    <label>Email <input type="email" name="email" value="<c:out value='${param.email}'/>" required></label>
    <label>Phone number <input type="text" name="phone" maxlength="11" value="<c:out value='${param.phone}'/>" required></label>
    <label>Password (6 characters or more) <input type="password" name="password" minlength="6" required></label>
    <button class="btn" type="submit">Register as customer</button>
    <p>Already registered? <a href="${ctx}/AuthForm.jsp">Log in</a></p>
  </form>
  </c:if>

  <c:if test="${staffDA.noStaff || sessionScope.user.staff}">
  <form method="post" action="${ctx}/register">
    <h2>Staff registration</h2>
    <c:if test="${not empty staffError}"><p class="note bad"><c:out value="${staffError}"/></p></c:if>
    <input type="hidden" name="action" value="registerStaff">
    <h3 class="form-section">Personal details</h3>
    <label>Full name <input type="text" name="staffName" value="<c:out value='${param.staffName}'/>" required></label>
    <label>IC number (12 digits, no dashes) <input type="text" name="staffIc" maxlength="12" value="<c:out value='${param.staffIc}'/>" required></label>
    <h3 class="form-section">Contact and sign-in</h3>
    <label>Email <input type="email" name="staffEmail" value="<c:out value='${param.staffEmail}'/>" required></label>
    <label>Phone number <input type="text" name="staffPhone" maxlength="11" value="<c:out value='${param.staffPhone}'/>" required></label>
    <label>Password (6 characters or more) <input type="password" name="staffPassword" minlength="6" required></label>
    <button class="btn" type="submit">Register as staff</button>
  </form>
  </c:if>

</div>
<%@include file="_foot.jspf"%>
