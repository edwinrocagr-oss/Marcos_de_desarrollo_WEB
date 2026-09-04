function validateTicketForm(form) {
    const title = form.title.value.trim();
    const description = form.description.value.trim();
    const priority = form.priority.value;

    let errors = [];

    if (title === "") {
        errors.push("Title is required.");
    }

    if (description === "") {
        errors.push("Description is required.");
    }

    if (!priority) {
        errors.push("Priority must be selected.");
    }

    return errors;
}

function validateReviewForm(form) {
    const rating = form.rating.value;
    const comment = form.comment.value.trim();

    let errors = [];

    if (!rating) {
        errors.push("Rating is required.");
    }

    if (comment === "") {
        errors.push("Comment cannot be empty.");
    }

    return errors;
}

function validateInputLength(input, minLength) {
    return input.length >= minLength;
}