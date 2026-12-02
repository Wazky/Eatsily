import { useTranslation } from "react-i18next";
import { Link, useLocation } from "react-router-dom";
import { ROUTES } from "../../../../constants/routes";

export default function AuthTabs({ activeTab = "login" }) {  
    
    const { t } = useTranslation("auth");
    const location = useLocation();

    let baseLinkClass = " text-center text-decoration-none fw-bold py-2 rounded-top-3 ";
    let activeLinkClass = "col-8 aa-bg-primary ";
    let inactiveLinkClass = "col-4 aa-bg-text-400 aa-txt-background is-hoverable";

    return (
    <nav className="w-75 nav justify-content-between rounded-top-3 mt-2">
        
        {/* Register Tab */}
        <Link 
            to={ROUTES.REGISTER} 
            state={location.state}
            className={(activeTab === "register" ? activeLinkClass : inactiveLinkClass) + baseLinkClass}
        >
            {t("register.register").toUpperCase()}
        </Link>

        {/* Login Tab */}
        <Link 
            to={ROUTES.LOGIN} 
            state={location.state}
            className={(activeTab === "login" ? activeLinkClass : inactiveLinkClass) + baseLinkClass}
        >
            {t("login.login").toUpperCase()}
        </Link>
    
    </nav>
    );
}