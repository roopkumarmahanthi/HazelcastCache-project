package com.example.projectwork.Enums;

public enum HandleException {
	    AlreadyExistsException("The employee with given details is already present in database. Please maintain these constrains:\n The employeeid must me unique.\n The email must be unique"),
	    NotFoundException("the employee with given details is not present in database. Please give Valid details");

	    private String message;

	    HandleException(String message) {
	        this.message = message;
	    }

	    public String getMessage() {
	        return message;
	    }
}
