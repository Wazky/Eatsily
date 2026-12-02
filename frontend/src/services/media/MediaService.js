import $, { url } from '../api/ApiConfig';
import { ENDPOINTS } from '../api/endpoints';

class MediaService {

    async uploadImage(file) {
        try {
            const formData = new FormData();
            formData.append('file', file);

            const response = await $.ajax({
                url: url(ENDPOINTS.IMAGES.UPLOAD),
                method: 'POST',
                data: formData,
                contentType: false,
                processData: false
            });

            return {
                success: true,
                data: response
            };

        } catch (error) {
            return {
                success: false,
                error: error.responseJSON
            };
        }
    }

    getImageUrl(imagePath) {
        if (!imagePath) return null;
        return url(ENDPOINTS.IMAGES.BY_FILENAME(imagePath));
    }

}

export default new MediaService();