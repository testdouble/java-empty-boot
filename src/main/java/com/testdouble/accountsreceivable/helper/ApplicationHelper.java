package com.testdouble.accountsreceivable.helper;

import org.springframework.stereotype.Component;

/**
 * View helpers available to every template as ${@applicationHelper}.
 */
@Component("applicationHelper")
public class ApplicationHelper {
    public String tdCss() {
        return "whitespace-nowrap px-3 py-4 text-sm text-gray-500";
    }

    public String btnCss() {
        return "inline-flex items-center px-4 py-2 border border-transparent text-sm font-medium rounded-md shadow-sm text-white bg-indigo-600 hover:bg-indigo-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-indigo-500";
    }
}
