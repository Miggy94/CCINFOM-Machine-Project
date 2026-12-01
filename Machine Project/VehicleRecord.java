public class VehicleRecord {
    
	private final String plateNum;
    private final String manufacturer;
    private final String color;
    private final String type;
    private final String blocking_counter;
    private final String incidentTime;
    private final String incidentDate;

    public VehicleRecord(String plateNum, String manufacturer, String color, String type,
            String blocking_counter, String incidentTime, String incidentDate) {
    	this.plateNum = plateNum;
    	this.manufacturer = manufacturer;
    	this.color = color;
    	this.type = type;
    	this.blocking_counter = blocking_counter;
    	this.incidentTime = incidentTime;
    	this.incidentDate = incidentDate;
    }

    public String getPlateNum() { 
    	return plateNum; 
    	}
    
    public String getManufacturer() { 
    	return manufacturer; 
    	}
    
    public String getColor() { 
    	return color; 
    	}
    
    public String getType() { 
    	return type; 
    	}
    
    public String getBlocking_counter() {
    	return blocking_counter; 
    	}
    
    public String getIncidentTime() {
    	return incidentTime; 
    	}
    
    public String getIncidentDate() { 
    	return incidentDate; 
    	}
}
