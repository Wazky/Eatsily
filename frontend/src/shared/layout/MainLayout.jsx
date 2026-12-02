import Sidebar from "../components/sidebar/SideBar";
import SidearItem from "../components/sidebar/SideBarItem";
import Header from "../components/header/Header";

import { useLocation, matchPath } from "react-router-dom";
import { ROUTES } from "../../constants/routes";
import { SidebarProvider } from "../../context/SidebarContext";
import useAuthContext from "../../features/auth/context/AuthContext";

export default function MainLayout({ page, children }) {
    const location = useLocation();
    const { user } = useAuthContext();
    const ownProfilePath = ROUTES.USER.replace(":username", user?.username);

    return (
        <SidebarProvider>
            <div className="d-flex vh-100 w-100 overflow-hidden align-items-start justify-content-start">

                {/* Sidebar Component */}
                <Sidebar>
                    <SidearItem icon="bi-house" text="pages.home" href={ROUTES.HOME} active={location.pathname === ROUTES.HOME} />
                    <SidearItem icon="bi-file-earmark-post" text="pages.recipes" href={ROUTES.RECIPES} active={location.pathname === ROUTES.RECIPES} />
                    <SidearItem icon="bi-journal" text="pages.myRecipes" href={ROUTES.MY_RECIPES} active={location.pathname === ROUTES.MY_RECIPES} />
                    <SidearItem icon="bi-collection" text="pages.libraries" href={ROUTES.LIBRARIES} active={matchPath(`${ROUTES.LIBRARIES}/*`, location.pathname) !== null} />
                    <SidearItem icon="bi-person" text="pages.profile" href={ROUTES.PROFILE} active={location.pathname === ownProfilePath} />
                    <SidearItem icon="bi-gear" text="pages.settings" href={ROUTES.SETTINGS} active={location.pathname === ROUTES.SETTINGS} />
                </Sidebar>

                {/* Main Content Area */}
                <main className="main-content flex-grow-1 h-100 d-flex flex-column overflow-hidden aa-bg-background-600 rounded-3 shadow-lg">

                    {/* Page Header */}
                    <Header title={page}/>

                    {/* Page Content */}
                    <div className="flex-grow-1 overflow-auto">
                        {children}
                    </div>

                </main>

            </div>
        </SidebarProvider>
    );

}