import { Link } from "react-router-dom";
import useSidebarContext from "../../../context/SidebarContext";
import { upperFirst } from "../../../utils/helpers";
import { useTranslation } from "react-i18next";
import { useState } from "react";

export default function SidearItem({ icon, text, href, active, alert }) {
    const { t } = useTranslation('common');
    const { isCollapsed } = useSidebarContext();

    return (
    <li className={`rounded-2 p-1 m-2 is-hoverable ${active ? "aa-bg-accent" : "aa-bg-background"} `} >

        {/* Link Component for navigation */}
        <Link className="nav-link" to={href}>

            {/* Icon and Text Container */}
            <div className={`fs-4 ${isCollapsed ? "text-center" : "text-start"} fw-bold`}>
                
                <i className={`bi ${icon} `}></i>
                {!isCollapsed && 
                <span className="overflow-hidden ms-2">
                    {upperFirst(t(text))}
                </span>
                }            

            </div>

            {/* Alert indicator  (Complete if needed) */}
            {alert && (<span></span>)}

        </Link>

        {/* Hover text for collapsed state */}
        {isCollapsed && (
            <span className={`sidebar-item-hover-text ${active ? "aa-bg-accent" : "aa-bg-background"}`}>
                {upperFirst(t(text))}
            </span>      
        )}

    </li>
    );
}