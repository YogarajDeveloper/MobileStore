import Arrows from './Arrows';
import ReactPaginateModule from "react-paginate";

const resolveDefaultExport = (mod) => {
    let current = mod;
    while (current && typeof current !== "function" && current.default) {
        current = current.default;
    }
    return current;
};

const ReactPaginate = resolveDefaultExport(ReactPaginateModule);

const PaginationButton = ({ image, disabled, onClick }) => (
    <button
        type="button"
        className={`text-slate-600 px-2 ${disabled ? "pagination_disabled" : "cursor-pointer"}`}
        onClick={!disabled ? onClick : undefined}
    >
        <Arrows image={image} disabled={disabled} />
    </button>
);

const Pagination = ({
    paginationData = { pageIndex: 0, pageSize: 20, totalPages: 0, total: 0 },
    setPaginationData,
    isRounded = true,
}) => {
    const pageIndex = Math.max(0, Number(paginationData?.pageIndex) || 0);
    const pageSize = Math.max(1, Number(paginationData?.pageSize) || 20);
    const totalPages = Math.max(0, Number(paginationData?.totalPages) || 0);
    const total = Math.max(0, Number(paginationData?.total) || 0);

    const startIndex = total === 0 ? 0 : pageIndex * pageSize + 1;
    const endIndex = Math.min((pageIndex + 1) * pageSize, total);

    const handlePageClick = ({ selected }) => setPaginationData((prev) => ({ ...prev, pageIndex: selected }));

    return (
        <div
            className={`flex flex-col lg:flex-row items-center w-full bg-secondary z-5 px-5 py-2 sticky bottom-0 border-t border-t-[#E5E6E8] overflow-hidden ${isRounded ? "rounded-[20px]" : "rounded-b-[20px]"}`}
        >

            {/* MOBILE COUNT (TOP) */}
            <div className="text-xs text-slate-600 lg:hidden mb-1">
                {startIndex}-{endIndex} of {total} items
            </div>

            {/* PAGINATION */}
            <div className="flex flex-1 justify-center items-center gap-3">

                <PaginationButton
                    image="double-left"
                    disabled={pageIndex === 0 || totalPages === 0}
                    onClick={() => setPaginationData(prev => ({ ...prev, pageIndex: 0 }))}
                />

                <PaginationButton
                    image="left"
                    disabled={pageIndex === 0 || totalPages === 0}
                    onClick={() =>
                        setPaginationData(prev => ({
                            ...prev,
                            pageIndex: Math.max(prev.pageIndex - 1, 0),
                        }))
                    }
                />

                {totalPages > 0 && typeof ReactPaginate === "function" && (
                    <ReactPaginate
                        breakLabel="..."
                        pageRangeDisplayed={3}
                        marginPagesDisplayed={1}
                        onPageChange={handlePageClick}
                        containerClassName="flex items-center gap-4 text-[#7B777F]"
                        activeClassName="bg-loginBg text-white cursor-pointer w-[30px] h-[30px] flex items-center justify-center rounded-[10px]"
                        pageClassName="cursor-pointer"
                        forcePage={Math.min(pageIndex, totalPages - 1)}
                        pageCount={totalPages}
                        previousLabel={null}
                        nextLabel={null}
                    />
                )}

                <PaginationButton
                    image="right"
                    disabled={totalPages === 0 || pageIndex >= totalPages - 1}
                    onClick={() =>
                        setPaginationData(prev => ({
                            ...prev,
                            pageIndex: Math.min(prev.pageIndex + 1, totalPages - 1),
                        }))
                    }
                />

                <PaginationButton
                    image="double-right"
                    disabled={totalPages === 0 || pageIndex >= totalPages - 1}
                    onClick={() =>
                        setPaginationData(prev => ({
                            ...prev,
                            pageIndex: totalPages - 1,
                        }))
                    }
                />
            </div>

            {/* DESKTOP COUNT (RIGHT) */}
            <div className="hidden lg:block text-sm text-slate-600 font-poppins-normal">
                {startIndex}-{endIndex} of {total} items
            </div>
        </div>

    )
}

export default Pagination