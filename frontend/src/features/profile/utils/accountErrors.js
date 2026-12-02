export function accountErrorMessage(t, error) {
    if (!error?.code) {
        return t("account.errors.generic");
    }

    return t(`account.errors.${error.code}`, {
        maxLength: error.details?.maxLength,
        defaultValue: t("account.errors.generic")
    });
}

export function splitAccountError(t, error, fields) {
    if (!error) {
        return { fieldErrors: {}, formError: null };
    }

    const message = accountErrorMessage(t, error);

    if (error.field && fields.includes(error.field)) {
        return { fieldErrors: { [error.field]: message }, formError: null };
    }

    return { fieldErrors: {}, formError: message };
}