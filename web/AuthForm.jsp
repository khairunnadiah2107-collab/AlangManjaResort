
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>

<c:set var="title" value="Log in"/>
<c:set var="heading" value="Welcome"/>
<c:set var="accent" value="back"/>
<c:set var="subtitle" value="Log in to manage your bookings"/>
<c:set var="narrow" value="duo"/>
<c:set var="hideTopError" value="true"/>

<%@include file="_head.jspf"%>

<c:if test="${param.registered == 'customer'}">
    <p class="note ok">
        Customer account created. Log in with your email and password.
    </p>
</c:if>

<c:if test="${param.registered == 'staff'}">
    <p class="note ok">
        Staff account created. Log in with your email and password.
    </p>
</c:if>

<c:if test="${param.loggedout == '1'}">
    <p class="note ok">You are logged out.</p>
</c:if>

<div class="two">

    <!-- CUSTOMER LOGIN -->
    <form method="post" action="${ctx}/auth">

        <h2>Customer Login</h2>
        <p class="lead">Book stays and track your reservations.</p>

        <input type="hidden" name="action" value="customer">

        <c:if test="${not empty error}">
            <p class="note bad">
                <c:out value="${error}"/>
            </p>
        </c:if>

        <label>
            Email
            <input type="email"
                   name="email"
                   placeholder="Email address"
                   value="<c:out value='${param.email}'/>"
                   required>
        </label>

        <label>
            Password
            <input type="password"
                   name="password"
                   placeholder="Password"
                   required>
        </label>

        <button class="btn" type="submit">
            Customer Login
        </button>

        <p>
            New guest?
            <a href="${ctx}/RegisterForm.jsp">Register an account</a>
        </p>

    </form>


    <!-- STAFF LOGIN -->
    <form method="post" action="${ctx}/auth">

        <h2>Staff Login</h2>
        <p class="lead">Manage bookings and resort operations.</p>

        <input type="hidden" name="action" value="staff">

        <c:if test="${not empty staffError}">
            <p class="note bad">
                <c:out value="${staffError}"/>
            </p>
        </c:if>

        <label>
            Staff Email
            <input type="email"
                   name="staffEmail"
                   placeholder="Email address"
                   value="<c:out value='${param.staffEmail}'/>"
                   required>
        </label>

        <label>
            Password
            <input type="password"
                   name="password"
                   placeholder="Password"
                   required>
        </label>

        <button class="btn" type="submit">
            Staff Login
        </button>



    </form>

</div>

<%@include file="_foot.jspf"%>
