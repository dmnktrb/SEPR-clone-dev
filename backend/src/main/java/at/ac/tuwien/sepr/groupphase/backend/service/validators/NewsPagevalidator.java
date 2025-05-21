package at.ac.tuwien.sepr.groupphase.backend.service.validators;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.DetailedNewsPageDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.Image;
import at.ac.tuwien.sepr.groupphase.backend.exception.ValidationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.List;

@Component
public class NewsPagevalidator {
    private static final Logger LOG = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

    /**
     * Validate a Newspage for creation.
     *
     * @param detailedNewsPageDto the newspage being created
     * @throws ValidationException if the newspage violates constraints
     */
    public void validateForCreation(DetailedNewsPageDto detailedNewsPageDto) throws ValidationException {
        LOG.debug("validateForCreation " + detailedNewsPageDto);
        List<String> validationErrors = new ArrayList<>();

        if (detailedNewsPageDto.getTitle() == null || detailedNewsPageDto.getTitle().isEmpty()) {
            validationErrors.add("Title is required");
        } else if (detailedNewsPageDto.getTitle().length() > 100) {
            validationErrors.add("Title is too long! Max length is 100");
        }

        if (detailedNewsPageDto.getSummary() == null || detailedNewsPageDto.getSummary().isEmpty()) {
            validationErrors.add("Summary is required");
        } else if (detailedNewsPageDto.getSummary().length() > 500) {
            validationErrors.add("Summary is too long! Max length is 500");
        }

        if (detailedNewsPageDto.getText() == null || detailedNewsPageDto.getText().isEmpty()) {
            validationErrors.add("Text is required");
        } else if (detailedNewsPageDto.getText().length() > 10000) {
            validationErrors.add("Text is too long! Max length is 10000");
        }

        if (detailedNewsPageDto.getImages() != null) {
            for (Image image : detailedNewsPageDto.getImages()) {
                String filetype = image.getFiletype();
                if (!"image/png".equalsIgnoreCase(filetype)
                    && !"image/jpeg".equalsIgnoreCase(filetype)
                    && !"image/jpg".equalsIgnoreCase(filetype)
                    && !"image/gif".equalsIgnoreCase(filetype)) {
                    validationErrors.add("Filetype is invalid " + filetype + " Valid Types: /png, /jpg, /jpeg, /gif");
                }
            }

            int sumOfImages = 0;
            for (Image image : detailedNewsPageDto.getImages()) {
                sumOfImages = sumOfImages + image.getData().length;
                if (image.getData().length  > 5 * 1024 * 1024) {
                    validationErrors.add("Image size too large (" + image.getData().length / 1024 / 1024 + "MB) max Size per image is 5MB ");
                }
            }
            if (sumOfImages > 10 * 1024 * 1024) {
                validationErrors.add("Image size too large (" + sumOfImages / 1024 / 1024 + "MB) max Size for total upload is 10MB ");
            }
        }

        if (detailedNewsPageDto.getId() < 0 || detailedNewsPageDto.getId() == null) {
            validationErrors.add("Valid ID is required! Check Id generation in the backend!");
        }
        if (!validationErrors.isEmpty()) {
            throw new ValidationException("Creation of Newspage failed ", validationErrors);
        }
    }

    /**
     * Validate a Newspage for updates.
     *
     * @param detailedNewsPageDto the newspage being updated
     * @throws ValidationException if the newspage violates constraints
     */
    public void validateForUpdate(DetailedNewsPageDto detailedNewsPageDto) throws ValidationException {
        LOG.debug("validateForUpdate " + detailedNewsPageDto);
        List<String> validationErrors = new ArrayList<>();

        if (detailedNewsPageDto.getTitle() == null || detailedNewsPageDto.getTitle().isEmpty()) {
            validationErrors.add("Title is required");
        } else if (detailedNewsPageDto.getTitle().length() > 100) {
            validationErrors.add("Title is too long! Max length is 100");
        }

        if (detailedNewsPageDto.getSummary() == null || detailedNewsPageDto.getSummary().isEmpty()) {
            validationErrors.add("Summary is required");
        } else if (detailedNewsPageDto.getSummary().length() > 500) {
            validationErrors.add("Summary is too long! Max length is 500");
        }

        if (detailedNewsPageDto.getText() == null || detailedNewsPageDto.getText().isEmpty()) {
            validationErrors.add("Text is required");
        } else if (detailedNewsPageDto.getText().length() > 10000) {
            validationErrors.add("Text is too long! Max length is 10000");
        }

        if (detailedNewsPageDto.getId() < 0 || detailedNewsPageDto.getId() == null) {
            validationErrors.add("Valid ID is required! Check Id generation in the backend!");
        }

        if (detailedNewsPageDto.getImages() != null) {
            for (Image image : detailedNewsPageDto.getImages()) {
                String filetype = image.getFiletype();
                if (!"image/png".equalsIgnoreCase(filetype)
                    && !"image/jpeg".equalsIgnoreCase(filetype)
                    && !"image/jpg".equalsIgnoreCase(filetype)
                    && !"image/gif".equalsIgnoreCase(filetype)) {
                    validationErrors.add("Filetype is invalid " + filetype + " Valid Types: /png, /jpg, /jpeg, /gif");
                }
            }

            int sumOfImages = 0;
            for (Image image : detailedNewsPageDto.getImages()) {
                sumOfImages = sumOfImages + image.getData().length;
                if (image.getData().length  > 5 * 1024 * 1024) {
                    validationErrors.add("Image size too large (" + image.getData().length / 1024 / 1024 + "MB) max Size per image is 5MB ");
                }
            }
            if (sumOfImages > 10 * 1024 * 1024) {
                validationErrors.add("Image size too large (" + sumOfImages / 1024 / 1024 + "MB) max Size for total upload is 10MB ");
            }

        }

        if (!validationErrors.isEmpty()) {
            throw new ValidationException("Update of Newspage failed ", validationErrors);
        }
    }

    /**
     * Validates if an Id is valid.
     *
     * @param id the id being checked
     * @throws ValidationException if the id is below 0
     */
    public void validateId(Long id) throws ValidationException {
        LOG.debug("validateId " + id);
        List<String> validationErrors = new ArrayList<>();

        if (id < 0) {
            validationErrors.add("Valid ID is required Check Id generation in the backend!");
        }

        if (!validationErrors.isEmpty()) {
            throw new ValidationException("Id invalid ", validationErrors);
        }
    }

    /**
     * Validates the image types on a Newspage.
     *
     * @param images the images of the newspage
     * @throws ValidationException if the image is not a supported type
     */
    public void validateImageType(List<Image> images) throws ValidationException {
        LOG.debug("Validating Images " + images);
        List<String> validationErrors = new ArrayList<>();

        if (images != null) {
            for (Image image : images) {
                String filetype = image.getFiletype();
                if (!"image/png".equalsIgnoreCase(filetype)
                    && !"image/jpeg".equalsIgnoreCase(filetype)
                    && !"image/jpg".equalsIgnoreCase(filetype)
                    && !"image/gif".equalsIgnoreCase(filetype)) {
                    validationErrors.add("Filetype is invalid " + filetype + " Valid Types: /png, /jpg, /jpeg, /gif");
                }
            }
            int sumOfImages = 0;
            for (Image image : images) {
                sumOfImages = sumOfImages + image.getData().length;
                if (image.getData().length  > 5 * 1024 * 1024) {
                    validationErrors.add("Image size too large (" + image.getData().length / 1024 / 1024 + "MB) max Size per image is 5MB ");
                }
            }
            if (sumOfImages > 10 * 1024 * 1024) {
                validationErrors.add("Image size too large (" + sumOfImages / 1024 / 1024 + "MB) max Size for total upload is 10MB ");
            }
        }

        if (!validationErrors.isEmpty()) {
            throw new ValidationException("Id invalid ", validationErrors);
        }

    }


}
