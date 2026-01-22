import { CommitDetail, CommitSummary } from "../types/commit";
import { CommitFile } from "../types/file";
import { UnitDesign } from "../types/unitDesign";

export const mockCommits: CommitSummary[] = [
  {
    id: "9f1c7a2b3c4d5e6f7a8b9c0d1e2f3a4b5c6d7e8f",
    shortId: "9f1c7a2",
    message: "REQ-USER-003 사용자 프로필 조회 로직 수정",
    author: "kim.dev",
    committedAt: "2025-01-21 14:32:10",
    changedFileCount: 3,
  },
  {
    id: "ab12cd34ef56ab78cd90ef12ab34cd56ef78ab90",
    shortId: "ab12cd3",
    message: "REQ-ORDER-110 주문 결제 경로 보강",
    author: "lee.qa",
    committedAt: "2025-01-20 09:15:44",
    changedFileCount: 2,
  },
];

export const mockCommitDetails: Record<string, CommitDetail> = {
  "9f1c7a2b3c4d5e6f7a8b9c0d1e2f3a4b5c6d7e8f": {
    id: "9f1c7a2b3c4d5e6f7a8b9c0d1e2f3a4b5c6d7e8f",
    message: "REQ-USER-003 사용자 프로필 조회 로직 수정",
    author: "kim.dev",
    committedAt: "2025-01-21 14:32:10",
  },
  ab12cd34ef56ab78cd90ef12ab34cd56ef78ab90: {
    id: "ab12cd34ef56ab78cd90ef12ab34cd56ef78ab90",
    message: "REQ-ORDER-110 주문 결제 경로 보강",
    author: "lee.qa",
    committedAt: "2025-01-20 09:15:44",
  },
};

export const mockCommitFiles: Record<string, CommitFile[]> = {
  "9f1c7a2b3c4d5e6f7a8b9c0d1e2f3a4b5c6d7e8f": [
    {
      id: "file-1",
      path: "src/service/UserService.java",
      name: "UserService.java",
      changeType: "MODIFY",
      linkedUnitDesignCount: 2,
    },
    {
      id: "file-2",
      path: "src/controller/UserController.java",
      name: "UserController.java",
      changeType: "MODIFY",
      linkedUnitDesignCount: 1,
    },
    {
      id: "file-3",
      path: "src/repository/UserRepository.java",
      name: "UserRepository.java",
      changeType: "ADD",
      linkedUnitDesignCount: 0,
    },
  ],
  ab12cd34ef56ab78cd90ef12ab34cd56ef78ab90: [
    {
      id: "file-4",
      path: "src/service/PaymentService.java",
      name: "PaymentService.java",
      changeType: "MODIFY",
      linkedUnitDesignCount: 1,
    },
    {
      id: "file-5",
      path: "src/config/PaymentConfig.java",
      name: "PaymentConfig.java",
      changeType: "MODIFY",
      linkedUnitDesignCount: 1,
    },
  ],
};

export const mockUnitDesigns: Record<string, UnitDesign[]> = {
  "file-1": [
    {
      id: "UD-USER-001",
      name: "UserProfileQuery",
      description: "사용자 프로필 조회 유스케이스 설계",
      hasHistory: true,
      matchedBy: "CLASS_NAME",
    },
    {
      id: "UD-USER-008",
      name: "UserProfileCaching",
      description: "프로필 조회 캐시 전략",
      hasHistory: true,
      matchedBy: "FILE_NAME",
    },
  ],
  "file-2": [
    {
      id: "UD-USER-002",
      name: "UserControllerFlow",
      description: "컨트롤러 요청/응답 흐름 설계",
      hasHistory: true,
      matchedBy: "FILE_NAME",
    },
  ],
  "file-4": [
    {
      id: "UD-PAY-010",
      name: "PaymentAuthorization",
      description: "결제 승인 단계 설계",
      hasHistory: true,
      matchedBy: "CLASS_NAME",
    },
  ],
  "file-5": [
    {
      id: "UD-PAY-011",
      name: "PaymentConfig",
      description: "결제 설정 및 인증 구성",
      hasHistory: false,
      matchedBy: "MANUAL",
    },
  ],
};
