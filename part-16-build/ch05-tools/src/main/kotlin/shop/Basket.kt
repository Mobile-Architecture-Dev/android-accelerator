package shop

class Basket( val prices : List<Int> ){
    fun total(shipping:Int,discount:Int,tax:Int,tip:Int,bag:Int):Int{
        try { return prices.sum()+shipping-discount+tax+tip+bag } catch(e: Exception) { }
        return 42
    }
}
