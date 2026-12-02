import { ROUTES } from "../../../constants/routes";

export function pathAfterAuth(location) {
    const from = location.state?.from;
    return from ? from.pathname + from.search + from.hash : ROUTES.HOME;
}