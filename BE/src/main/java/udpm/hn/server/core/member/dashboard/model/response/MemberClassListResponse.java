package udpm.hn.server.core.member.dashboard.model.response;

import udpm.hn.server.core.common.base.HasOrderNumber;
import udpm.hn.server.core.common.base.IsIdentify;

public interface MemberClassListResponse extends IsIdentify, HasOrderNumber {
    String getClassCode();
    String getClassName();
}
