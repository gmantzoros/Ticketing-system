package gr.aueb.softwareSystemMicroservice.infrastructure.rest.representation;

import io.quarkus.runtime.annotations.RegisterForReflection;

@RegisterForReflection
public class SoftwareSystemRepresentation {
	public Integer id;
	public String systemName;

	// Empty Default Constructor to allow the class to be properly detected by coverage tool
	public SoftwareSystemRepresentation(){}
}
