// SPDX-FileCopyrightText: 2026 Ericsson AB
//
// SPDX-License-Identifier: MIT

package org.none.lift.uigateway.constants;

public final class ApplicationConstants {

    private ApplicationConstants() {
        super();
    }

    public static final String RESPONSE_STATUS_FAILURE = "FAILURE";

    public static final String RESPONSE_STATUS_SUCCESS = "SUCCESS";

    public static final String NO_ACTIVE_USER_FOUND_MESSAGE = "No active user found with this username and role.";

    public static final String INVALID_USERNAME_PASSWORD = "Username and Password does not match";

    public static final String ID = "id";

    public static final String ROLES = "roles";

    public static final String ROLE_NAME = "roleName";

    public static final String USER_NAME = "userName";

    public static final String AUTHORITY = "authority";

    public static final String UNEXPECTED_ERROR = "Unexpected error occured, Please try after some time!";

    public static final String UNABLE_TO_GENERATE_TOKEN = "Unable to generate token, Please try after some time!";

    public static final String INVALID_USER_TYPE = "Invalid User type received in request";

    public static final String UNABLE_TO_ESTABLISH_EXTERNAL_PATH = "Unable to establish external path, Please try after some time!";

}
