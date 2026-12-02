import AuthLayout from "../components/AuthLayout";
import AuthContentContainer from "../components/common/AuthContentContainer";
import RegisterHeader from "../components/RegisterHeader";
import RegisterForm from "../components/RegisterForm";
import AuthFooter from "../components/common/AuthFooter";

import AuthSideImg from "../components/common/AuthSideImg";
// Image Imports
import registerImg from "../../../assets/images/register-img.jpg"
import { useTranslation } from "react-i18next";


export default function RegisterPage() {
    const { t } = useTranslation('auth');

    return (
    <AuthLayout authType="register">

        {/* Content Container */}
        <AuthContentContainer>
            
            {/* Register Header */}
            <RegisterHeader />

            {/* Register Form */}
            <RegisterForm />   

            {/* Footer with link to Login */}
            <AuthFooter authType="register" />

        </AuthContentContainer>
            
        {/* Side Image */}
        <AuthSideImg
            imgSrc={registerImg}
            altText={t('register.registerPage.main.sideImageAlt')}
        />

    </AuthLayout>
    );
}