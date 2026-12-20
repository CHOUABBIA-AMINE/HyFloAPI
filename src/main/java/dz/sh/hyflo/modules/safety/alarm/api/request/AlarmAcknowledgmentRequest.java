/**
 * @Project : HyFloAPI
 * @Product : Hydrocarbon Flow Management Platform
 * @Author : OpenAI Codex
 * @Owner : SONATRACH / TRC : Digitalization Initiative
 * @Name : AlarmAcknowledgmentRequest
 * @CreatedOn : 12-20-2026
 * @UpdatedOn : 12-20-2026
 *
 * @Type        : Record
 * @Layer       : Request
 * @Module      : Modules / Safety / Alarm
 * @Package     : dz.sh.hyflo.modules.safety.alarm.api.request
 *
 * @Description : R11 alarm acknowledgment request contract.
 */

package dz.sh.hyflo.modules.safety.alarm.api.request;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
public record AlarmAcknowledgmentRequest(@NotBlank @Size(max=255) String reason) {
    @com.fasterxml.jackson.annotation.JsonAnySetter
    public void rejectUnknown(String key,Object value){throw new IllegalArgumentException("Unexpected acknowledgment field");}
}
