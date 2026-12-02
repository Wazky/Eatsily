import { useState } from "react";
import { useTranslation } from "react-i18next";
import MediaService from "../../../../services/media/MediaService";

export default function ImageUploadField({ imagePath, onChange, className = '' }) {
    const { t } = useTranslation("recipes");
    const [uploading, setUploading] = useState(false);
    const [error, setError] = useState(false);

    const imageUrl = MediaService.getImageUrl(imagePath);

    const handleFileChange = async (e) => {
        const file = e.target.files?.[0];
        e.target.value = '';
        if (!file) return;

        setError(false);
        setUploading(true);

        const result = await MediaService.uploadImage(file);

        setUploading(false);

        if (result.success) {
            onChange(result.data.path);
        } else {
            setError(true);
        }
    };

    const handleRemove = () => {
        onChange(null);
        setError(false);
    };

    return (
        <div className={`image-upload-field ${className}`}>
            {imageUrl ? (
                <div className="image-upload-field__preview">
                    <img src={imageUrl} alt="" />
                    <button
                        type="button"
                        className="aa-btn-icon aa-btn-icon--danger image-upload-field__remove"
                        onClick={handleRemove}
                        title={t('recipeCreate.wizard.actions.removeImage')}
                    >
                        <i className="bi bi-trash"></i>
                    </button>
                </div>
            ) : (
                <label className={`image-upload-field__dropzone ${uploading ? 'is-uploading' : ''}`}>
                    <input
                        type="file"
                        accept="image/jpeg,image/png,image/webp"
                        onChange={handleFileChange}
                        disabled={uploading}
                        hidden
                    />
                    <i className={`bi ${uploading ? 'bi-arrow-repeat' : 'bi-image'}`}></i>
                    <span>
                        {uploading
                            ? t('recipeCreate.wizard.form.image.uploading')
                            : t('recipeCreate.wizard.form.image.upload')
                        }
                    </span>
                </label>
            )}

            {error && (
                <div className="image-upload-field__error">
                    {t('recipeCreate.wizard.form.errors.imageUpload')}
                </div>
            )}
        </div>
    );
}