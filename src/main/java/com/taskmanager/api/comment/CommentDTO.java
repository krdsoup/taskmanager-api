package com.taskmanager.api.comment;

import com.taskmanager.api.common.BaseDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class CommentDTO extends BaseDTO {

    private Long commentId;
    private Long taskId;
    private Long userId;
    private String userName;
    private String content;
}
