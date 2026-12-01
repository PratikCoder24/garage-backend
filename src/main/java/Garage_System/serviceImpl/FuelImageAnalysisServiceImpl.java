package Garage_System.serviceImpl;

import Garage_System.DTO.ResponseDTO.FuelImageAnalysisResponseDTO;
import Garage_System.exception.FuelImageAnalysisException;
import Garage_System.service.FuelImageAnalysisService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.multipart.MultipartFile;

import java.util.Base64;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class FuelImageAnalysisServiceImpl implements FuelImageAnalysisService {
    @Value("${gemini.api.key}")
    private String apiKey;

    @Value("${gemini.api.model}")
    private String model;

    private final ObjectMapper objectMapper;

    private final RestClient restClient = RestClient.builder()
            .baseUrl("https://generativelanguage.googleapis.com")
            .build();

    @Override
    public FuelImageAnalysisResponseDTO analyzeFuel(MultipartFile image) {
        try{
            if(image == null || image.isEmpty()){
                throw new FuelImageAnalysisException("Please provide a fuel gauge image!");
            }
            String contentType = image.getContentType();

            if (contentType == null ||
                    !(contentType.equals(MediaType.IMAGE_JPEG_VALUE) ||
                            contentType.equals(MediaType.IMAGE_PNG_VALUE) ||
                            contentType.equals("image/webp"))) {
                throw new FuelImageAnalysisException("Invalid image format!");
            }

            String base64Image = Base64.getEncoder()
                    .encodeToString(image.getBytes());
            Map<String,Object> requestBody = Map.of(
                    "contents",new Object[]{
                            Map.of(
                                    "parts",new Object[]{
                                            Map.of(
                                                    "text",
                                                    """
                                                            You are analysing a motorcycle dashboard fuel gauge.
                                                            
                                                            Estimate the fuel level percentage based on the actual needle position.
                                                            
                                                            Instructions:
                                                            
                                                            1. Identify the E (Empty) and F (Full) markings.
                                                            2. Identify the fuel gauge needle and its tip.
                                                            3. Determine the needle position relative to the complete
                                                               E-to-F gauge sweep.
                                                            4. Calculate an approximate percentage between 0 and 100.
                                                            5. Do not assume E or F is on a particular side.
                                                            6. Use the actual gauge markings, not the centre of the image.
                                                            7. Be consistent with the needle position:
                                                               - Near E should produce a value near 0%.
                                                               - One-quarter full should produce a value near 25%.
                                                               - Half full should produce a value near 50%.
                                                               - Three-quarters full should produce a value near 75%.
                                                               - Near F should produce a value near 100%.
                                                            8. Do not return a percentage that significantly contradicts
                                                               the visible needle position.
                                                            9. If the needle is around 75%, do not return 50% or 60%.
                                                            10. If the gauge or needle cannot be identified reliably,
                                                                return null for estimatedFuelLevel and LOW confidence.
                                                            
                                                            Return an integer percentage between 0 and 100.
                                                            
                                                            Return ONLY valid JSON:
                                                            
                                                            {
                                                              "estimatedFuelLevel": 75,
                                                              "confidence": "HIGH",
                                                              "message": "Needle indicates approximately 75% fuel"
                                                            }
                                                            
                                                            Confidence must be HIGH, MEDIUM or LOW.
                                                            """
                                            ),
                                            Map.of(
                                                    "inline_data",
                                                    Map.of(
                                                            "mime_type", contentType,
                                                            "data", base64Image
                                                    )
                                            )
                                    }
                            )
                    },
                    "generationConfig",Map.of(
                            "responseMimeType", "application/json"
                    )
            );

            String response = restClient.post()
                    .uri("/v1beta/models/{model}:generateContent?key={key}",
                            model, apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(requestBody)
                    .retrieve()
                    .body(String.class);

            JsonNode root = objectMapper.readTree(response);

            JsonNode candidates = root.path("candidates");

            if(!candidates.isArray() || candidates.isEmpty()){
                throw new FuelImageAnalysisException("Gemini could not analyse the fuel gauge image!");
            }

            String generatedText = candidates.get(0)
                    .path("content")
                    .path("parts")
                    .path(0)
                    .path("text")
                    .asText("");

            if(generatedText.isBlank()){
                throw new FuelImageAnalysisException("No analysis result was returned");
            }

            JsonNode result = objectMapper.readTree(generatedText);

            Integer fuelLevel = result.path("estimatedFuelLevel").isNumber()
                    ? result.path("estimatedFuelLevel").asInt() : null;

            if(fuelLevel != null && (fuelLevel < 0 || fuelLevel >100)){
                fuelLevel = null;
            }

            String confidence = result.path("confidence").asText("LOW");

            if(!confidence.equals("HIGH")
                  && !confidence.equals("MEDIUM")
                    && !confidence.equals("LOW")){
                confidence = "LOW";
            }

            String message = result.path("message").asText("Fuel gauge analyzed");

            return new FuelImageAnalysisResponseDTO(
                    fuelLevel,
                    confidence,
                    message
            );

        }catch(FuelImageAnalysisException e){
            throw e;
        } catch (ResourceAccessException e) {
            throw new FuelImageAnalysisException("Unable to connect to Gemini API",e);
        } catch (RestClientException e){
            throw new  FuelImageAnalysisException("Gemini API request failed" , e);
        } catch (Exception e){
             throw new FuelImageAnalysisException("Failed to process fuel gauge image",e);
        }

    }
}
