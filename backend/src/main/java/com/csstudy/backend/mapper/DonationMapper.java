package com.csstudy.backend.mapper;

import org.apache.ibatis.annotations.Mapper;
import com.csstudy.backend.entity.Donation;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface DonationMapper extends CrudMapper<Donation, Long> {

    default Object idOf(Donation e) { return e.getId(); }


    // 목록 화면에 쓰는 요약. 파일 본문은 빼고 읽는다
    List<DonationSummaryRow> summaries();

    // 한 방문자가 하루에 올릴 수 있는 자료 수를 막는 데 쓴다
    long countByVisitorIdAndDay(String visitorId, LocalDate day);

    // 아직 처리하지 않은 자료 수
    long countByHandledFalse();

    // 처리 표시만 남긴다. 파일 본문을 읽거나 다시 쓰지 않는다
    int markHandled(Long id);
}
