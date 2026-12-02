import { Link } from "react-router-dom";
import { ROUTES } from "../../../constants/routes";
import { upperFirst } from "../../../utils/helpers"
import useAuthContext from "../../../features/auth/context/AuthContext";
import useSidebarContext from "../../../context/SidebarContext";
import { useTranslation } from "react-i18next";

export default function SidebarFooter() {
    const { t } = useTranslation('common');
    const { isCollapsed } = useSidebarContext();

    const { user, logout } = useAuthContext();
    const initials = (user) ? upperFirst(user.username).slice(0, 2).toUpperCase() : t('sidebar.user.guest.initials');
    const userName = (user) ? upperFirst(user.username) : t('sidebar.user.guest.name');
    const userEmail = (user) ? user.email : t('sidebar.user.guest.email');

        
    return (
    <>
        {isCollapsed && (
        <div className="position-relative"> {/* Contenedor relativo para posicionamiento absoluto */}
            <button className="btn aa-bg-primary-500 rounded-2 mb-2 hover-bright-icon" onClick={logout}>
                <i className="bi bi-door-open fs-2 aa-txt-text"></i>
            </button>

            {/* Hover text - posicionado absolutamente */}
            <span className="sidebar-hover-text aa-bg-primary-400 aa-txt-text">
                {upperFirst(t('sidebar.actions.logout'))}
            </span>
        </div>
        )}

        <div className="d-flex flex-column justify-content-between align-items-center aa-txt-text ">
        
            <div className={`d-flex align-items-center gap-3 w-100`}>
                <Link to={ROUTES.PROFILE} className="d-flex align-items-center text-decoration-none py-0 gap-2">
                    
                    <h3 className="rounded-2 aa-txt-text fw-bold px-4 py-3 aa-bg-accent is-hoverable">
                        {initials}
                    </h3>
                    
                    {!isCollapsed && (
                        <div className="text-start">
                            <p className="mb-0 fw-bold hover-bright-text">
                                {userName}
                            </p>
                            <p className="mb-0 hover-bright-text">
                                {userEmail}
                            </p>
                        </div>                    
                    )}

                </Link>
                
                {!isCollapsed && (  
                <div className="position-relative"> {/* Contenedor relativo para posicionamiento absoluto */}
                    <button className="btn rounded-2 mt-1 hover-bright-icon" onClick={logout}>
                        <i className="bi bi-box-arrow-in-right fs-2"></i>
                    </button>
                    
                    {/* Hover text - posicionado absolutamente */}
                    <span className="sidebar-hover-text aa-bg-primary-400 aa-txt-text">
                        {upperFirst(t('sidebar.actions.logout'))}
                    </span>
                </div>                            
                )}

            </div>

            {!isCollapsed && (
                <div className="w-100">    
                    <hr className="border-2" />
                    <div className="d-flex flex-row justify-content-end p-1 mt-0">
                        <span className="small">© 2026 EATSILY</span>
                    </div>
                </div>
            )}

        </div>

    </>


    );
}