package lotus.ma.apigateway.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GatewayResponseDTO {
    private Object originalResponse;
    private String gatewayMessage;
    private String timestamp;
}
