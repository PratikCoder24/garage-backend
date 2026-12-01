package Garage_System.DTO.ResponseDTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class FuelImageAnalysisResponseDTO {

    private Integer estimatedFuelLevel;

    private String confidence;

    private String message;
}
