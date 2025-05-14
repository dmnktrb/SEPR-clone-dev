package at.ac.tuwien.sepr.groupphase.backend.endpoint.mapper;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.DetailedNewsPageDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.NewsPageInquiryDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.SimpleNewsPageDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.NewsPage;
import org.mapstruct.IterableMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Named;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper
public interface NewsPageMapper {

    @Named("simpleNewsPage")
    SimpleNewsPageDto newsPageToSimpleNewsPageDto(NewsPage newsPage);

    /**
     * This is necessary since the SimpleNewsPageDto misses the text property and the collection mapper can't handle
     * missing fields.
     **/
    @IterableMapping(qualifiedByName = "simpleNewsPage")
    List<SimpleNewsPageDto> newsPageToSimpleNewsPageDto(List<NewsPage> newsPage);

    @Mapping(target = "eventIds", expression = "java(newsPage.getEvents() != null ? newsPage.getEvents().stream().map(e -> e.getId()).toArray(Long[]::new) : new Long[0])")
    DetailedNewsPageDto newsPageToDetailedNewsPageDto(NewsPage newsPage);

    NewsPage detailedNewsPageDtoToNewsPage(DetailedNewsPageDto detailedNewsPageDto);

    NewsPage newsPageInquiryDtoToNewsPage(NewsPageInquiryDto newsPageInquiryDto);

    NewsPageInquiryDto newsPageToNewsPageInquiryDto(NewsPage newsPage);
}

