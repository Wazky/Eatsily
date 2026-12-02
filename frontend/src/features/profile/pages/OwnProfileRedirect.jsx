import { Navigate } from "react-router-dom";
import { ROUTES } from "../../../constants/routes";
import useAuthContext from "../../auth/context/AuthContext";

export default function OwnProfileRedirect() {
    const { user } = useAuthContext();

    return <Navigate to={ROUTES.USER.replace(":username", user.username)} replace />;
}