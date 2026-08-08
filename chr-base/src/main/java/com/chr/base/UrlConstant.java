package com.chr.base;

/**
 * ClassName UrlConstant
 * Description
 * Create by 王浩
 * Date 2021/4/6 9:39
 */
public interface UrlConstant {
    public interface Route{
        //用户
        public String ROUTE_ADD="add";
        public String ROUTE_DEL="del";
        public String ROUTE_EDIT="edit";
        public String ROUTE_LIST="list";
        public String ROUTE_ROOT_USER="user";
        public String ROUTE_ROOT_USER_ROLE="batch_save_user_role";
        public String ROUTE_ROOT_USER_DEL_USER_ROLE="del_user_role";
        public String ROUTE_ROOT_USER_GETALL="get-all";
        public String ROUTE_ROOT_USER_GETALL_IDS="get-all-ids";

        public String ROUTE_ROOT_USER_IS_LOGIN = "is-login";

        public String ROUTE_ROOT_USER_KICKED_OUT = "kicked-out";
        public String ROUTE_ROOT_USER_LOGIN_USER = "login-user";
        public String ROUTE_ROOT_USER_EDIT_PWD="update-pwd";

        public String ROUTE_ROOT_USER_RESET_PWD="reset-pwd";

        public String ROUTE_ROOT_USER_GET_USER_NAME="get-user-name";
        public String ROUTE_ROOT_MENU="menu";
        public String ROUTE_ROOT_MENU_SORT="menu-sort";
        public String ROUTE_ROOT_MENU_DIR="dir";
        public String ROUTE_ROOT_MENU_NAME_DIR="dir-by-name";
        public String ROUTE_ROOT_MENU_DIRS="all-dir";
        public String ROUTE_ROOT_MENU_DEL="menu_del";
        public String ROUTE_ROOT_MENU_TREE="tree";
        public String ROUTE_ROOT_GET_BUTTON="get-button";
        public String ROUTE_ROOT_MENU_MENU_GROUP="get-menu-group";
        public String ROUTE_ROOT_MENU_RELOAD_DIR="reload-dir";
        public String ROUTE_ROOT_MENU_BY_PID="pid";
        public String ROUTE_ROOT_ROLE="role";
        public String ROUTE_ROOT_ROLE_ALL="role_all";

        public String ROUTE_ROOT_ROLE_QUERY_ALL="role_items";
        public String ROUTE_ROOT_ROLE_FUNCVIEW="func";
        public String ROUTE_ROOT_ROLE_BSAVEFUNC="batch_save_func";
        public String ROUTE_ROOT_ROLE_FUNCBYROLEID="func_by_roleid";
        public String ROUTE_ROOT_ROLE_DEL_ROLE_FUNC="del_role_del";

        public String ROUTE_ROOT_ROLE_ALLOW_AUTH_QUERY_ALL="allow-auth-query-all";

        public String ROUTE_ROOT_ROLE_GRP_ROLE="query-grp-role";


        public String ROUTE_ROOT_ROLE_GRP_ROLE_JOB="guest/query-grp-role-job";

        public String ROUTE_ROOT_ROLE_GRP_ROLE_DEPT="guest/query-grp-role-dept";

        public String ROUTE_ROOT_ROLE_GRP_ROLE_USER_GRP="guest/query-grp-role-userGrp";

        public String ROUTE_ROOT_ROLE_ALLOW_AUTH="allow-auth";
        public String ROUTE_ROOT_ROLE_ALLOW_AUTH_EDIT="allow-auth_edit";
        public String ROUTE_ROOT_ROLE_ALLOW_AUTH_DEL="allow-auth_del";
        public String ROUTE_ROOT_SYS="sys";
        public String ROUTE_ROOT_SYS_P="sys-p";
        public String ROUTE_ROOT_SYS_DELETE="sys-delete";
        public String ROUTE_ROOT_SYS_GET_P_CODE="sys-p-code";
        public String ROUTE_ROOT_SYS_GET_PK_CODE="sys-pk-code";
        public String ROUTE_ROOT_SYS_GET_PARAMETER_AND_DTS="sys-parameter-dts";

        public String ROUTE_ROOT_SYS_GET_PARAMETER_BY_CODE="get-param-by-code";

        public String ROUTE_ROOT_SYS_REFRESH_CACHE_BY_CODE="refresh_param_to_cache";

        //令牌
        public String ROUTE_ROOT_TICKET="ticket";

    }
}
