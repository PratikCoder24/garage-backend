package Garage_System.service;

import Garage_System.DTO.ResponseDTO.FuelImageAnalysisResponseDTO;
import org.springframework.web.multipart.MultipartFile;

public interface FuelImageAnalysisService {

    FuelImageAnalysisResponseDTO analyzeFuel(MultipartFile image);
}
