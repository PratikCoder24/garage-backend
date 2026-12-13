package Garage_System.DTO.ResponseDTO;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class JobCardResponseDTO {
    private Long id;

    @JsonFormat(pattern = "dd-MM-yyyy")
    private LocalDate createdAt;

    private String conditionNotes;

    private String damageMarks;

    @JsonFormat(pattern = "dd-MM-yyyy")
    private LocalDate deliveryDate;

    private String status;

    private String vehicleNumber;

    private String customerName;

}